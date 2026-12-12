function login(username) {
    return new Promise(function (resolve, reject) {
        setTimeout(() => {}, 500);
        if (username.length > 0) {
            resolve({"id": 1, "username": username})
        } else {
            reject(Error("Username can't be empty"));
        }
    })
}

function getCart(user) {
    return new Promise(function (resolve, reject) {
        setTimeout(() => {}, 500);
        if (Object.hasOwn(user, "id")) {
            resolve({"id": user.id, "username": user.username, cart: [{"item": "milk", "price": 5, "qty": 3}, {"item": "bananas", "price": 0.25, "qty": 6}, {"item": "eggs", "price": 3, "qty": 1}]});
        } else {
            reject(Error("User not found"));
        }
    });
}

function placeOrder(user) {
    return new Promise(function (resolve, reject) {
        setTimeout(() => {}, 500);
        if (Object.hasOwn(user, "cart")) {
            console.log(`Receipt | Number of items: ${user.cart.reduce((a, b) => a + b.qty, 0)} | Price: ${user.cart.reduce((a, b) => a + (b.qty + b.price), 0)}`);
        } else {
            reject(Error("Cart not found"));
        }
    });
}

login("Alice")
    .then((res) => { getCart(res)
                        .then((res) => { placeOrder(res)
                                            .then((res) => { console.log(res) })
                                            .catch((error) => console.log(error));})
                        .catch((error) => console.log(error)); })
    .catch((error) => console.log(error));


