export {};

interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Create Partial utility type
type UpdateBook = Partial<Book>


// Create original book object
let b : Book = {id: 101, title: "Frankenstein", author: "Mary Shelley", price: 500}


// Create update object
let ub : UpdateBook = {price: 600};
// let ub : Book = {price: 600}; Missing id, title, and author

let newB : Book = {...b, ...ub};

// Display updated details
console.log(`Original Book Price: ${b.price}`);
console.log(`Updated Book Price: ${newB.price}`);
