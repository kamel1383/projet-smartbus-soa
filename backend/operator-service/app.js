import express from "express";
import { randomUUID } from "node:crypto";
import { MongoClient, ObjectId } from "mongodb";
import { createRemoteJWKSet, jwtVerify } from "jose";
import { Kafka } from "kafkajs";

const app = express();

app.disable("x-powered-by");
app.use(express.json({ limit: "16kb" }));

// MongoDB
const mongo = new MongoClient(
  process.env.MONGODB_URI ??
    "mongodb://mongo:27017/smartbus_v2_operators",
  { serverSelectionTimeoutMS: 5000 },
);

await mongo.connect();

const operators = mongo.db().collection("operators");

// Keycloak
const keys = createRemoteJWKSet(
  new URL(
    process.env.KEYCLOAK_JWK_URL ??
      "http://keycloak:8080/realms/smartbus/protocol/openid-connect/certs",
  ),
  { timeoutDuration: 5000 },
);

// Kafka
const kafka = new Kafka({
  clientId: "operator-service",
  brokers: (process.env.KAFKA_BROKERS ?? "kafka:9092")
    .split(",")
    .map((broker) => broker.trim()),
  connectionTimeout: 3000,
  requestTimeout: 5000,
  retry: { retries: 3 },
});

const producer = kafka.producer();

await producer.connect();

function fail(status, message) {
  const error = new Error(message);
  error.status = status;
  return error;
}

async function requireAdmin(req, res, next) {
  const authorization = req.headers.authorization ?? "";
  const match = /^Bearer ([^\s]+)$/i.exec(authorization);

  if (!match) {
    res.set("WWW-Authenticate", "Bearer");
    return res.status(401).json({
      message: "Authentication required",
    });
  }

  let payload;

  try {
    const result = await jwtVerify(match[1], keys, {
      issuer: "http://localhost:9080/realms/smartbus",
      audience: "smartbus-api",
      algorithms: ["RS256"],
      requiredClaims: ["sub", "exp", "iat"],
    });

    payload = result.payload;
  } catch {
    res.set("WWW-Authenticate", "Bearer");

    return res.status(401).json({
      message: "Token verification failed",
    });
  }

  const roles = payload.realm_access?.roles;

  if (!Array.isArray(roles) || !roles.includes("ADMIN")) {
    return res.status(403).json({
      message: "Administrator role required",
    });
  }

  next();
}

function objectId(id) {
  if (!/^[a-f0-9]{24}$/i.test(id)) {
    throw fail(400, "Invalid operator ID");
  }

  return new ObjectId(id);
}

function readBody(body) {
  if (
    typeof body?.name !== "string" ||
    typeof body?.city !== "string"
  ) {
    throw fail(400, "Name and city are required");
  }

  const name = body.name.trim();
  const city = body.city.trim();

  if (!name || !city || name.length > 100 || city.length > 100) {
    throw fail(400, "Name and city must contain 1 to 100 characters");
  }

  return { name, city };
}

function toResponse(operator) {
  return {
    id: operator._id.toString(),
    name: operator.name,
    city: operator.city,
  };
}

async function publishCreated(operator) {
  const event = {
    eventId: randomUUID(),
    type: "OPERATOR_CREATED",
    operatorId: operator.id,
    name: operator.name,
    city: operator.city,
    occurredAt: new Date().toISOString(),
  };

  await producer.send({
    topic: "operator-created",
    messages: [
      {
        key: operator.id,
        value: JSON.stringify(event),
      },
    ],
  });
}

app.get("/health", async (req, res) => {
  await mongo.db().command({ ping: 1 });
  res.json({ status: "UP" });
});

app.get("/api/v1/operators", async (req, res) => {
  const result = await operators.find().toArray();
  res.json(result.map(toResponse));
});

app.get("/api/v1/operators/:id", async (req, res) => {
  const operator = await operators.findOne({
    _id: objectId(req.params.id),
  });

  if (!operator) {
    throw fail(404, "Operator not found");
  }

  res.json(toResponse(operator));
});

app.post("/api/v1/operators", requireAdmin, async (req, res) => {
  const data = readBody(req.body);
  const result = await operators.insertOne(data);

  const operator = {
    id: result.insertedId.toString(),
    ...data,
  };

  let eventPublished = false;

  try {
    await publishCreated(operator);
    eventPublished = true;
  } catch (error) {
    console.error("Operator saved, but Kafka publication failed:", error.message);
  }

  res
    .location(`/api/v1/operators/${operator.id}`)
    .status(201)
    .json({
      ...operator,
      eventPublished,
    });
});

app.put("/api/v1/operators/:id", requireAdmin, async (req, res) => {
  const id = objectId(req.params.id);
  const data = readBody(req.body);

  const result = await operators.updateOne(
    { _id: id },
    { $set: data },
  );

  if (result.matchedCount === 0) {
    throw fail(404, "Operator not found");
  }

  res.json({ id: id.toString(), ...data });
});

app.delete("/api/v1/operators/:id", requireAdmin, async (req, res) => {
  const result = await operators.deleteOne({
    _id: objectId(req.params.id),
  });

  if (result.deletedCount === 0) {
    throw fail(404, "Operator not found");
  }

  res.status(204).end();
});

app.use((req, res) => {
  res.status(404).json({ message: "Endpoint not found" });
});

app.use((error, req, res, next) => {
  if (res.headersSent) {
    return next(error);
  }

  if (error.type === "entity.parse.failed") {
    return res.status(400).json({ message: "Invalid JSON" });
  }

  const status =
    Number.isInteger(error.status) &&
    error.status >= 400 &&
    error.status <= 599
      ? error.status
      : 500;

  res.status(status).json({
    message: status >= 500 ? "Service unavailable" : error.message,
  });
});

const port = Number(process.env.PORT ?? 3004);

app.listen(port, "0.0.0.0", () => {
  console.log(`Operator service listening on port ${port}`);
});