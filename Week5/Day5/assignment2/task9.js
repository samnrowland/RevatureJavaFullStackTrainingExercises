async function getFirstThreePosts() {
    for (i = 1; i <= 3; i++) {
        try {
            let res = await fetch(`https://jsonplaceholder.typicode.com/posts/${i}`)
            if (res.ok) {
                let data = await res.json();
                let postDiv = document.createElement("div");
                postDiv.innerHTML = `<h3>${data.title}</h3><p>${data.body}</p>`
                document.getElementById("firstThreePosts").append(postDiv);

            } else {
                throw new Error("Post not found: " + res.status);
            }   
        } catch (error) {
            console.log(error);
        }
    }
}

document.addEventListener("DOMContentLoaded", (e) => {
    getFirstThreePosts()
})

let postForm = document.getElementById("postForm");

postForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    let postId = document.getElementById("postId").value;
    try {
        let res = await fetch(`https://jsonplaceholder.typicode.com/posts/${postId}`)
        if (res.ok) {
            let data = await res.json();
            document.getElementById("title").textContent = data.title;
            document.getElementById("body").textContent = data.body;
        } else {
            throw new Error("Post not found: " + res.status);
        }   
    } catch (error) {
        console.log(error);
    }
})

