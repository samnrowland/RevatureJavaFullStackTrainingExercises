const orderJSON = '{"orderId": 1042, "customer": {"name": "Ravi", "city": "Pune"}, "items": [{"item": "Pen", "price": 20, "qty": 5}, {"item": "Book", "price": 350, "qty": 2}, {"item": "Bag", "price": 900, "qty": 1}]}';
let orderParsed = JSON.parse(orderJSON);
console.log(`Customer | Name: ${orderParsed.customer.name} | City: ${orderParsed.customer.city}`);
let itemArray = orderParsed.items;
itemArray.map((i) => {
    console.log(`${i.item} x ${i.qty} = ₹${i.qty * i.price}`)
});
console.log(itemArray.reduce((a, b) => a + b.price, 0));
orderParsed.status = "PLACED";
order = JSON.stringify(orderParsed, null, 2);
console.log(order);