#!/usr/bin/env bash
set -euo pipefail

PYTHON_BIN="${PYTHON_BIN:-}"
if [ -z "$PYTHON_BIN" ]; then
  if command -v python3 >/dev/null 2>&1; then
    PYTHON_BIN="python3"
  elif command -v python >/dev/null 2>&1; then
    PYTHON_BIN="python"
  else
    echo "Error: Python interpreter not found (python3/python)." >&2
    exit 1
  fi
fi

for i in products.json; do
  "$PYTHON_BIN" parse_metadata_json.py "$i"

  [ -f cronos_products.csv ] || { echo "Error: cronos_products.csv was not generated." >&2; exit 1; }
  [ -f cronos_product_rankings.csv ] || { echo "Error: cronos_product_rankings.csv was not generated." >&2; exit 1; }
  [ -f cronos_product_inventory.csv ] || { echo "Error: cronos_product_inventory.csv was not generated." >&2; exit 1; }

  ./cassandra-loader -f cronos_products.csv -host localhost -schema "cronos.products(asin, title, description, price, imUrl, also_bought, also_viewed, bought_together, buy_after_viewing, brand, categories,num_reviews,num_stars,avg_stars)" -maxInsertErrors 10000 -maxErrors 10000 -charsPerColumn 256000
  ./cassandra-loader -f cronos_product_rankings.csv -host localhost -schema "cronos.product_rankings(asin, category, sales_rank, title, price, imurl, num_reviews, num_stars, avg_stars)" -maxInsertErrors 10000 -maxErrors 10000 -charsPerColumn 256000
  ./cassandra-loader -f cronos_product_inventory.csv -host localhost -schema "cronos.product_inventory(asin, quantity)"
  rm -f ./*.csv*
done
