async function getUserData(userId) {
    try {
        console.time()
        const [user, posts, todos] = await Promise.all([
            fetch(`https://jsonplaceholder.typicode.com/users/${userId}`).then(res => res.json()),
            fetch(`https://jsonplaceholder.typicode.com/posts?userId=${userId}`).then(res => res.json()),
            fetch(`https://jsonplaceholder.typicode.com/todos?userId=${userId}`).then(res => res.json())
        ]);
        console.timeEnd()
        console.timeLog(); // 30.837890625 ms

        document.getElementById("userName").textContent = "Name: " + user.name;
        document.getElementById("userCompany").textContent = "Company: " + user.company.name;
        document.getElementById("numPosts").textContent = `${posts.length} post(s)`;
        let firstThreePosts = document.getElementById("firstThreePosts");
        firstThreePosts.replaceChildren();
        for (i = 0; i < 3; i++) {
            let postTitle = document.createElement("p");
            postTitle.textContent = posts[i].title;
            firstThreePosts.appendChild(postTitle);
        }
        let numTodosCompleted = todos.filter((t) => t.completed).length;
        document.getElementById("todosCompleted").textContent = `${numTodosCompleted} of ${todos.length} completed`;
    } catch (error) {
        console.log("An error occurred: " + error);
    }
}

let userForm = document.getElementById("userForm");

userForm.addEventListener("submit", (e) => {
    e.preventDefault();
    let userId = document.getElementById("userId").value;
    console.log(userId);
    getUserData(userId);
})