"""Exercise the deployed listing flow using a disposable database."""

import argparse
from urllib.parse import urljoin
from uuid import uuid4

from playwright.sync_api import expect, sync_playwright


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("page_url", help="Full URL of market/index.html")
    parser.add_argument("--channel", default="chrome", help="Installed Chromium browser channel")
    args = parser.parse_args()
    listings_url = urljoin(args.page_url, "../api/listings")
    title = f"Phone smoke test {uuid4().hex}"

    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(channel=args.channel)
        try:
            page = browser.new_page(**playwright.devices["Pixel 7"])
            page.set_default_timeout(5000)
            with page.expect_request(lambda request: request.method == "GET" and "/api/listings" in request.url) as initial_get:
                page.goto(args.page_url)
            assert initial_get.value.url == listings_url, initial_get.value.url
            assert page.evaluate("window.innerWidth") == page.viewport_size["width"], "Mobile viewport is scaled"

            page.get_by_label("Seller's Item").fill(f"  {title}  ")
            page.get_by_label("Seller's Price").fill("12.34")
            page.get_by_label("Product's Condition").fill("Good")
            with page.expect_response(lambda response: response.url == listings_url and response.request.method == "POST") as post:
                page.get_by_role("button", name="Post Listing").click()
            assert post.value.status == 201, f"POST returned {post.value.status}"

            listing = page.get_by_role("listitem").filter(has_text=title)
            expect(listing).to_have_text(f"{title} — ¥12.34 — Good")
            with page.expect_response(lambda response: response.url == listings_url and response.request.method == "GET") as refreshed_get:
                page.reload()
            assert refreshed_get.value.ok, f"GET returned {refreshed_get.value.status}"
            matches = [row for row in refreshed_get.value.json() if row["title"] == title]
            assert len(matches) == 1, matches
            assert matches[0]["price"] == 12.34 and matches[0]["itemCondition"] == "Good", matches
            expect(listing).to_have_text(f"{title} — ¥12.34 — Good")
        finally:
            browser.close()

    print(f"PASS: mobile form POST, reload and manual refresh ({title})")


if __name__ == "__main__":
    main()
