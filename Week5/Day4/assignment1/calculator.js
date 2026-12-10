function addition(a, b) {
    return a + b;
}

function subtraction(a, b) {
    return a - b;
}

function multiplication(a, b) {
    return a * b;
}

function division(a, b) {
    return a / b;
}

function calculator(a, b, callback) {
    return callback(a, b);
}

console.log(calculator(9, 3, addition));
console.log(calculator(9, 3, subtraction));
console.log(calculator(9, 3, multiplication));
console.log(calculator(9, 3, division));