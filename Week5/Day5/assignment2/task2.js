function isValidJSON(text) {
    try {
        JSON.parse(text);
        return true;
    } catch (error) {
        console.log(error);
        return false;
    }
}

console.log(isValidJSON('{"name": "Asha", "age": 25}'))
console.log(isValidJSON("{'name': 'Asha'}")) // Single quotes are not allowed
console.log(isValidJSON('{"name": "Asha", "age": 25,}')) // Trailing comma
console.log(isValidJSON('[1, 2, 3]'))
console.log(isValidJSON('{name: "Asha"}')) // All keys must be strings