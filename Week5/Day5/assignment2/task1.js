class Product {

    constructor(id, name, price, inStock, tags) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.inStock = inStock;
        this.tags = tags;
        this.createdOn = new Date();
        this.discount = undefined;
    }

    getLabel() {
        return `Name: ${this.name} | Price: ${this.price}`;
    }
}

let p = new Product(1, "Milk", 5, true, ["dairy", "perishable"]);
console.log(p);
console.log(p.getLabel());
let pJSON = JSON.stringify(p);
console.log(pJSON);
let pRevert = JSON.parse(pJSON);
console.log(pRevert);
// console.log(pRevert.getLabel());

// discount is removed after JSON.stringify as it was undefined
// createdOn is changed to a string after JSON.stringify
// getLabel can't be called after JSON.parse as the data no longer belongs to a Product object after JSON.stringify and therefore pRevert is not a Product