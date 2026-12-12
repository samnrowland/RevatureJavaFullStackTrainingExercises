function getUsers() {
    let result = document.getElementById("result");
    result.replaceChildren();
    result.textContent = "Loading...";
    fetch("https://jsonplaceholder.typicode.com/users")
    .then((res) => res.json())
    .then((data) => {
        result.replaceChildren();
        data.forEach(user => {
            let card = document.createElement("div");
            card.textContent = `Username: ${user.name} | Email: ${user.email} | City: ${user.address.city}`;
            result.appendChild(card);
        });
    })
    .catch((error) => {
        result.textContent = "An error occurred: " + error;
    })
}