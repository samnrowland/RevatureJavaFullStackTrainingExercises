export {};

interface Vehicle {
    id?: number;
    brand?: string;
    model?: string;
}

// Use Required
type VehicleRequired = Required<Vehicle>

// Use Readonly
type VehicleReadOnly = Readonly<VehicleRequired>


// Create vehicle object
let v : VehicleReadOnly = {id: 101, brand: "Toyota", model: "Innova"};


// Display vehicle details
console.log(`Vehicle ID: ${v.id}`);
console.log(`Vehicle Brand: ${v.brand}`);
console.log(`Vehicle Model: ${v.model}`);

// Try modifying vehicle brand
// v.brand = "Ford"; Cannot assign to 'brand' because it is a read-only property.
