const accessToken = sessionStorage.getItem("accessToken");
const diaryList = document.getElementById("diaryList");
const errorMessage = document.getElementById("errorMessage");

async function loadDiaries() {
    try {
        const response = await fetch("/diaries/me", {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${accessToken}`
            }
        });

        if (!response.ok) {
            errorMessage.textContent = "일기 목록을 불러오지 못했습니다.";
            return;
        }

        const diaries = await response.json();

        renderDiaries(diaries);

    } catch (error) {
        errorMessage.textContent = "서버와 통신할 수 없습니다.";
        console.error(error);
    }
}

function renderDiaries(diaries) {
    diaryList.replaceChildren();

    if (diaries.length === 0) {
        const emptyMessage = document.createElement("p");
        emptyMessage.className = "empty-message";
        emptyMessage.textContent = "아직 작성한 일기가 없습니다.";

        diaryList.appendChild(emptyMessage);
        return;
    }

    diaries.forEach(diary => {
        const card = document.createElement("article");
        card.className = "diary-card";

        const date = document.createElement("p");
        date.className = "diary-date";
        date.textContent = diary.date;

        const title = document.createElement("h3");
        title.textContent = diary.title || "제목 없는 일기";

        const content = document.createElement("p");
        content.className = "diary-content";
        content.textContent = diary.content || "";

        card.tabIndex = 0;
        card.setAttribute("role", "button");

        card.addEventListener("click", () => {
            loadDiaryDetail(diary.id);
        });

        card.addEventListener("keydown", (event) => {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                loadDiaryDetail(diary.id);
            }
        });

        card.append(date, title, content);
        diaryList.appendChild(card);
    });
}

if (!accessToken) {
    window.location.replace("/");
} else {
    loadDiaries();
}

const diaryDetail = document.getElementById("diaryDetail");

async function loadDiaryDetail(id) {
    errorMessage.textContent = "";

    try {
        const response = await fetch(`/diaries/${id}`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${accessToken}`
            }
        });

        if (!response.ok) {
            errorMessage.textContent = "일기를 불러오지 못했습니다.";
            return;
        }

        const diary = await response.json();

        document.getElementById("detailDate").textContent =
            diary.date;

        document.getElementById("detailTitle").textContent =
            diary.title || "제목 없는 일기";

        document.getElementById("detailContent").textContent =
            diary.content || "";

        diaryDetail.showModal();

    } catch (error) {
        errorMessage.textContent = "서버와 통신할 수 없습니다.";
        console.error(error);
    }
}

document.getElementById("closeDetailBtn")
    .addEventListener("click", () => {
        diaryDetail.close();
    });