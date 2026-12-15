export {};

// Declare a tuple
let student : [number, string, number] = [101, "Amit", 85];

// Display student details
console.log(`Student ID: ${student[0]}`);
console.log(`Student Name: ${student[1]}`);
console.log(`Marks: ${student[2]}`)

// Use deconstructing
let [id, name, marks] = student;

// Display name in uppercase
console.log(`Student Name in Uppercase: ${name.toUpperCase()}`);

// student = ["Amit", 101, 85]; The order of the types of elements is defined when creating a tuple