function checkStock(item, qty) {
    return new Promise(function (resolve, reject) {
        setTimeout(() => {}, 1000);
        if (qty > 0) {
            resolve(`${qty} ${item}(s) available`);
        } else{
            reject(Error(`Out of stock: ${item}`));
        }
    })
}

console.log("Checking stock...");
checkStock("pen", 10).then((res) => console.log(res)).catch((error) => console.log(error)).finally(() => console.log("Stock check complete"));
checkStock("book", 3).then((res) => console.log(res)).catch((error) => console.log(error)).finally(() => console.log("Stock check complete"));
checkStock("bag", 0).then((res) => console.log(res)).catch((error) => console.log(error)).finally(() => console.log("Stock check complete"));

// "Checking stock..." is printed first as it occurs before the calls, then the results of the Promises, then "Stock check complete" for each Promise as they are contained within finally blocks. 
// Each Promise is ran asynchronously, so all of the results are printed before any of the "Stock check complete" messages.