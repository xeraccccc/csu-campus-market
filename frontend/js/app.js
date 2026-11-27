const list = document.querySelector("#listings");

fetch("/campus-loop/api/listings")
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