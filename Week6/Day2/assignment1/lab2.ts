export {};

interface Product {
    id: number;
    name: string;
    price: number;
    category: string;
}

// Create ProductKeys using keyof
type ProductKeys = keyof Product;

// Create product object
let p : Product = {id: 100, name: "Laptop", price: 55000, category: "Technology"};


// Create displayProductProperty() function
function displayProductProperty(product : Product, key : keyof Product) : void {
    console.log(`Product Property: ${key}`);
    console.log(`Value: ${product[key]}`);
}


// Call the function
displayProductProperty(p, "name");
displayProductProperty(p, "price");
// displayProductProperty(p, "brand"); Compiler rejects "brand" as it's not a key of Product

