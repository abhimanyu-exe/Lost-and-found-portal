const foundItemForm = document.getElementById("foundItemForm");

foundItemForm.addEventListener("submit", function (event) {
    event.preventDefault();
    const formData = new FormData(foundItemForm);
    const category = formData.get("category");
    const location = formData.get("location");
    const foundDate = formData.get("foundDate");
    const itemPhoto = formData.get("itemPhoto");
    if (!category || !location) {
        alert("Please fill both category and location.");
        return;
    }
    console.log(category);
    console.log(location);
    console.log(foundDate);
    console.log(itemPhoto);
});
