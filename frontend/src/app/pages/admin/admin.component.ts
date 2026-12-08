import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  inject,
  OnInit,
} from "@angular/core";

import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { HttpClient } from "@angular/common/http";
import { firstValueFrom } from "rxjs";

import { errorMessage } from "../../core/api.service";

type Section =
  | "buses"
  | "stations"
  | "routes"
  | "fares"
  | "operators"
  | "categories";

interface Item {
  id: string;
  [key: string]: any;
}

interface Field {
  key: string;
  label: string;
  type: "text" | "number" | "station";
  required: boolean;
  min?: number;
  max?: number;
  maxLength?: number;
}

@Component({
  standalone: true,
  changeDetection: ChangeDetectionStrategy.Eager,
  imports: [CommonModule, FormsModule],
  templateUrl: "./admin.component.html",
})
export class AdminComponent implements OnInit {
  private http = inject(HttpClient);
  private cdr = inject(ChangeDetectorRef);

  sections: Section[] = [
    "buses",
    "stations",
    "routes",
    "fares",
    "operators",
    "categories",
  ];

  section: Section = "buses";

  items: Item[] = [];
  stations: Item[] = [];

  form: Record<string, string | number> = {};
  formOpen = false;
  editingId = "";

  busy = false;
  error = "";
  success = "";

  page = 0;
  totalPages = 1;

  private definitions: Record<Section, Field[]> = {
    buses: [
      {
        key: "registrationNumber",
        label: "Registration number",
        type: "text",
        required: true,
        maxLength: 30,
      },
      {
        key: "capacity",
        label: "Capacity",
        type: "number",
        required: true,
        min: 1,
        max: 200,
      },
    ],

    stations: [
      {
        key: "name",
        label: "Station name",
        type: "text",
        required: true,
        maxLength: 100,
      },
      {
        key: "city",
        label: "City",
        type: "text",
        required: true,
        maxLength: 100,
      },
    ],

    routes: [
      {
        key: "code",
        label: "Code",
        type: "text",
        required: true,
        maxLength: 20,
      },
      {
        key: "name",
        label: "Route name",
        type: "text",
        required: true,
        maxLength: 100,
      },
      {
        key: "departureStationId",
        label: "Departure station",
        type: "station",
        required: true,
      },
      {
        key: "arrivalStationId",
        label: "Arrival station",
        type: "station",
        required: true,
      },
    ],

    fares: [
      {
        key: "name",
        label: "Fare name",
        type: "text",
        required: true,
        maxLength: 100,
      },
      {
        key: "amountMillimes",
        label: "Amount in millimes",
        type: "number",
        required: true,
        min: 0,
        max: 1000000,
      },
    ],

    operators: [
      {
        key: "name",
        label: "Operator name",
        type: "text",
        required: true,
        maxLength: 100,
      },
      {
        key: "city",
        label: "City",
        type: "text",
        required: true,
        maxLength: 100,
      },
    ],

    categories: [
      {
        key: "name",
        label: "Category name",
        type: "text",
        required: true,
        maxLength: 50,
      },
      {
        key: "description",
        label: "Description",
        type: "text",
        required: false,
        maxLength: 200,
      },
    ],
  };

  get fields(): Field[] {
    return this.definitions[this.section];
  }

  get columns(): Field[] {
    // The category collection uses the summary projection.
    return this.section === "categories"
      ? this.fields.filter((field) => field.key === "name")
      : this.fields;
  }

  get endpoint(): string {
    return this.section === "categories"
      ? "/catalog/categories"
      : "/api/v1/" + this.section;
  }

  ngOnInit(): void {
    void this.load();
  }

  async choose(section: Section): Promise<void> {
    if (this.busy) return;

    this.section = section;
    this.page = 0;
    this.formOpen = false;
    this.error = "";
    this.success = "";
    this.items = [];

    await this.load();
  }

  async load(): Promise<void> {
    if (this.busy) return;

    this.busy = true;
    this.error = "";

    try {
      await this.fetchItems();
    } catch (error) {
      this.error = errorMessage(error);
    } finally {
      this.busy = false;
      this.cdr.markForCheck();
    }
  }

  private async fetchItems(): Promise<void> {
    if (this.section === "categories") {
      const response = await firstValueFrom(
        this.http.get<any>(
          `${this.endpoint}?page=${this.page}&size=20`,
        ),
      );

      const categories = response._embedded?.categories ?? [];

      this.items = categories.map((item: any) => ({
        ...item,
        id: this.categoryId(item),
      }));

      this.totalPages = response.page?.totalPages ?? 1;
    } else {
      this.items = await firstValueFrom(
        this.http.get<Item[]>(this.endpoint),
      );

      this.totalPages = 1;
    }

    if (this.section === "routes") {
      this.stations = await firstValueFrom(
        this.http.get<Item[]>("/api/v1/stations"),
      );
    }
  }

  openNew(): void {
    this.editingId = "";
    this.form = {};
    this.error = "";
    this.success = "";

    for (const field of this.fields) {
      this.form[field.key] =
        field.type === "number" ? (field.min ?? 0) : "";
    }

    this.formOpen = true;
  }

  async edit(item: Item): Promise<void> {
    if (this.busy) return;

    this.busy = true;
    this.error = "";
    this.success = "";

    try {
      // Fetch the complete item, including category description.
      const fullItem = await firstValueFrom(
        this.http.get<any>(
          this.endpoint + "/" + encodeURIComponent(item.id),
        ),
      );

      this.editingId = item.id;
      this.form = {};

      for (const field of this.fields) {
        this.form[field.key] =
          fullItem[field.key] ??
          (field.type === "number" ? (field.min ?? 0) : "");
      }

      this.formOpen = true;
    } catch (error) {
      this.error = errorMessage(error);
    } finally {
      this.busy = false;
      this.cdr.markForCheck();
    }
  }

  async save(): Promise<void> {
    if (this.busy) return;

    if (
      this.section === "routes" &&
      this.form["departureStationId"] === this.form["arrivalStationId"]
    ) {
      this.error = "Departure and arrival stations must be different.";
      return;
    }

    this.busy = true;
    this.error = "";
    this.success = "";

    try {
      if (this.editingId) {
        await firstValueFrom(
          this.http.put(
            this.endpoint + "/" + encodeURIComponent(this.editingId),
            this.form,
          ),
        );

        this.success = "Changes saved.";
      } else {
        const result = await firstValueFrom(
          this.http.post<any>(this.endpoint, this.form),
        );

        this.success =
          this.section === "operators" &&
          result?.eventPublished === false
            ? "Operator created, but its Kafka event could not be published."
            : "Record created.";
      }

      this.formOpen = false;
      await this.fetchItems();
    } catch (error) {
      this.error = errorMessage(error);
    } finally {
      this.busy = false;
      this.cdr.markForCheck();
    }
  }

  async remove(item: Item): Promise<void> {
    if (this.busy) return;

    if (!window.confirm("Delete this record?")) return;

    this.busy = true;
    this.error = "";
    this.success = "";

    try {
      await firstValueFrom(
        this.http.delete(
          this.endpoint + "/" + encodeURIComponent(item.id),
        ),
      );

      if (this.section === "categories" && this.items.length === 1) {
        this.page = Math.max(0, this.page - 1);
      }

      this.formOpen = false;
      this.success = "Record deleted.";

      await this.fetchItems();
    } catch (error) {
      this.error = errorMessage(error);
    } finally {
      this.busy = false;
      this.cdr.markForCheck();
    }
  }

  async changePage(direction: number): Promise<void> {
    const nextPage = this.page + direction;

    if (
      this.busy ||
      nextPage < 0 ||
      nextPage >= this.totalPages
    ) {
      return;
    }

    this.page = nextPage;
    await this.load();
  }

  display(item: Item, field: Field): string {
    if (field.type === "station") {
      const station = this.stations.find(
        (station) => station.id === item[field.key],
      );

      return station?.["name"] ?? "Unknown station";
    }

    if (field.key === "amountMillimes") {
      return (Number(item[field.key]) / 1000).toFixed(3) + " TND";
    }

    return String(item[field.key] ?? "—");
  }

  private categoryId(item: any): string {
    if (item.id) return String(item.id);

    const href = item._links?.self?.href;

    if (!href) {
      throw new Error("Category identifier is missing.");
    }

    const path = new URL(href, window.location.origin).pathname;

    return decodeURIComponent(
      path.split("/").filter(Boolean).pop() ?? "",
    );
  }
}