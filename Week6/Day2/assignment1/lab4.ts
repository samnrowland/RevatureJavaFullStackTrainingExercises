export {};

interface Customer {
    id: number;
    name: string;
    email: string;
    password: string;
}

// Use Pick
type CustomerContact = Pick<Customer, "name" | "email">

// Use Omit
type CustomerPublic = Omit<Customer, "password">

// Create objects
let cContact : CustomerContact = {name: "Priya", email: "priya@gmail.com"};
let cPublic : CustomerPublic = {id: 101, name: "Priya", email: "priya@gmail.com"}
// let cPublic : CustomerPublic = {id: 101, name: "Priya", email: "priya@gmail.com", password: "secret"}

// Display details
console.log("Customer Contact Information:");
console.log(`Name: ${cContact.name}`);
console.log(`Email: ${cContact.email}`);
console.log();

console.log("Customer Public Information:");
console.log(`ID: ${cPublic.id}`);
console.log(`Name: ${cPublic.name}`);
console.log(`Email: ${cPublic.email}`);
