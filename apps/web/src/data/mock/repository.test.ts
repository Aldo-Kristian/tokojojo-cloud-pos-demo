import { beforeEach, describe, expect, it, vi } from "vitest";

async function freshMockRepository() {
  vi.resetModules();
  return (await import("./repository")).mockRepository;
}

describe("mock dashboard stock balances", () => {
  beforeEach(() => {
    vi.resetModules();
  });

  it("derives low stock from each product-location balance", async () => {
    const repo = await freshMockRepository();
    const products = await repo.listProducts();
    const target = products[0]!;
    await repo.saveProduct({
      ...target,
      warehouseStock: 20,
      storeStock: 20,
      minStock: 25,
      minStoreStock: 10,
      active: true,
    });

    const summary = await repo.getDashboardSummary("ALL");

    expect(
      summary.lowStock.filter((row) => row.productId === target.id),
    ).toEqual([
      {
        productId: target.id,
        productName: target.name,
        sku: target.sku,
        location: "WH-BACK",
        qty: 20,
        minQty: 25,
        status: "MENIPIS",
      },
    ]);
    expect(
      summary.stockStatus.aman +
        summary.stockStatus.menipis +
        summary.stockStatus.habis,
    ).toBe(products.length * 2);
  });

  it("includes inactive products with the same policy as the API", async () => {
    const repo = await freshMockRepository();
    const products = await repo.listProducts();
    const target = products[0]!;
    await repo.saveProduct({
      ...target,
      warehouseStock: 0,
      storeStock: 20,
      minStock: 25,
      minStoreStock: 10,
      active: false,
    });

    const summary = await repo.getDashboardSummary("ALL");
    const rows = summary.lowStock.filter((row) => row.productId === target.id);

    expect(rows).toEqual([
      {
        productId: target.id,
        productName: target.name,
        sku: target.sku,
        location: "WH-BACK",
        qty: 0,
        minQty: 25,
        status: "HABIS",
      },
    ]);
    expect(
      summary.stockStatus.aman +
        summary.stockStatus.menipis +
        summary.stockStatus.habis,
    ).toBe(products.length * 2);
  });
});

describe("mock categories", () => {
  beforeEach(() => {
    vi.resetModules();
  });

  it("adds created categories to listCategories and rejects duplicates", async () => {
    const repo = await freshMockRepository();
    expect(await repo.listCategories()).not.toContain("Kategori Baru");

    expect(await repo.createCategory("  Kategori Baru  ")).toBe(
      "Kategori Baru",
    );
    expect(await repo.listCategories()).toContain("Kategori Baru");
    await expect(repo.createCategory("Kategori Baru")).rejects.toThrow(
      "Nama kategori sudah dipakai. Gunakan nama lain.",
    );
  });
});
