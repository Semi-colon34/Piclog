const loginForm = document.getElementById("loginForm");

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    sessionStorage.removeItem("accessToken");

    const email = document.getElementById("email").value;
    const pwd = document.getElementById("pwd").value;
    const errorMessage = document.getElementById("errorMessage");

    errorMessage.textContent = "";

    try {
        const response = await fetch("/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ email, pwd })
        });

        const data = await response.json();

        if (!response.ok) {
            errorMessage.textContent = data.message || "로그인에 실패했습니다.";
            return;
        }

        sessionStorage.setItem("accessToken", data.token);

        window.location.href = "/diary.html";

    } catch (error) {
        errorMessage.textContent = "서버와 통신할 수 없습니다.";
        console.error(error);
    }
});