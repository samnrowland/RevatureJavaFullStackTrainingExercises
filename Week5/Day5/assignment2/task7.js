let postForm = document.getElementById("postForm");

postForm.addEventListener("submit", (e) => {
    e.preventDefault();
    let postId = document.getElementById("postId").value;
    try {
        fetch(`https://jsonplaceholder.typicode.com/posts/${postId}`)
        .then((res) => {
            if (res.ok) {
                return res.json();
            } else {
                // fetch doesn't reject on 404 status to allow for error handling
                throw new Error("Post not found: " + res.status);
            }
        })
        .then ((data) => {
            document.getElementById("title").textContent = data.title;
            document.getElementById("body").textContent = data.body;
        })
    } catch (error) {
        console.log(error);
    }
})