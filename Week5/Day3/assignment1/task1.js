function calculateSimpleInterest(principal, rate, timePeriod) {
    return (principal * rate * timePeriod) / 100
}

let principal = 5000;
let rate = 4;
let timePeriod = 2;
let si = calculateSimpleInterest(principal, rate, timePeriod);
console.log(`Simple Interest: ${si} | Total: ${principal + si}`);