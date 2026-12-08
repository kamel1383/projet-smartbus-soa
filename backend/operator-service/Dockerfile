FROM node:22-alpine

WORKDIR /app

COPY package.json .
RUN npm install --omit=dev

COPY app.js .

USER node
EXPOSE 3004

CMD ["npm", "start"]