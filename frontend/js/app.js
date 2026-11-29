const list = document.querySelector("#listings");

fetch("http://localhost:8080/campus-loop/api/listings")
  .then(response => {
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    return response.json();
  })
  .then(listings => {
    for (const listing of listings) {
      const item = document.createElement("li");
      item.textContent =
        `${listing.title} — ¥${listing.price.toFixed(2)} — ${listing.itemCondition}`;
      list.appendChild(item);
    }
  })
  .catch(error => {
    list.textContent = "Could not load listings.";
    console.error(error);
  });

const form = document.querySelector("#listing-form");

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const fields = new FormData(form);
    const listing = {
        title: fields.get("title"),
        price: Number(fields.get("price")),
        itemCondition: fields.get("itemCondition")
    };

    try {
        const response = await fetch("http://localhost:8080/campus-loop/api/listings", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(listing)
        });

        if (response.status !== 201) {
            throw new Error(`Server returned ${response.status}`);
        }

        window.location.reload();
    } catch (error) {
        alert(`Could not post the listing. ${error.message}`);
    }
});