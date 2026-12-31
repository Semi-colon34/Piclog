
const accessToken = sessionStorage.getItem("accessToken");
const diaryList = document.getElementById("diaryList");
const errorMessage = document.getElementById("errorMessage");

let selectedDiary = null;
let editingDiaryId = null;
let diaryData = [];

// 인증 실패 공통 처리
function handleAuthError(response) {
    if (response.status === 401 || response.status === 403) {
        sessionStorage.removeItem("accessToken");
        window.location.replace("/");
        return true;
    }

    return false;
}

async function loadDiaries() {
    try {
        const response = await fetch("/diaries/me", {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${accessToken}`
            }
        });

        if (handleAuthError(response)) return;

        if (!response.ok) {
            errorMessage.textContent = "일기 목록을 불러오지 못했습니다.";
            return;
        }

        diaryData = await response.json();

        renderDiaries(diaryData);

        if (typeof renderCalendar === "function") {
            renderCalendar();
        }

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

        if (handleAuthError(response)) return;

        if (!response.ok) {
            errorMessage.textContent = "일기를 불러오지 못했습니다.";
            return;
        }

        const diary = await response.json();
        selectedDiary = diary;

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

const diaryEditor = document.getElementById("diaryEditor");
const diaryForm = document.getElementById("diaryForm");
const editorError = document.getElementById("editorError");

function getToday() {
    const now = new Date();

    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

document.getElementById("createBtn")
    .addEventListener("click", () => {
        editingDiaryId = null;

        diaryForm.reset();
        editorError.textContent = "";

        document.getElementById("editorTitle").textContent =
            "일기 작성";

        let date = getToday();

        if (!calendarView.hidden) {
            const year = selectedDate.getFullYear();
            const month = String(selectedDate.getMonth() + 1).padStart(2, "0");
            const day = String(selectedDate.getDate()).padStart(2, "0");

            date = `${year}-${month}-${day}`;
        }

        document.getElementById("diaryDate").value = date;

        diaryEditor.showModal();
    });

document.getElementById("closeEditorBtn")
    .addEventListener("click", () => {
        diaryEditor.close();
    });

diaryForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    editorError.textContent = "";

    const date = document.getElementById("diaryDate").value;
    const title = document.getElementById("diaryTitle").value;
    const content = document.getElementById("diaryContent").value;

    try {
        const isEditing = editingDiaryId !== null;

        const url = isEditing
            ? `/diaries/${editingDiaryId}`
            : "/diaries";

        const response = await fetch(url, {
            method: isEditing ? "PUT" : "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${accessToken}`
            },
            body: JSON.stringify({ date, title, content })
        });

        if (handleAuthError(response)) return;

        if (!response.ok) {
            const data = await response.json();

            editorError.textContent =
                data.message || "일기를 저장하지 못했습니다.";

            return;
        }

        diaryEditor.close();
        await loadDiaries();

    } catch (error) {
        editorError.textContent = "서버와 통신할 수 없습니다.";
        console.error(error);
    }
});

document.getElementById("editBtn")
    .addEventListener("click", () => {
        if (!selectedDiary) return;

        editingDiaryId = selectedDiary.id;
        editorError.textContent = "";

        document.getElementById("editorTitle").textContent =
            "일기 수정";

        document.getElementById("diaryDate").value =
            selectedDiary.date;

        document.getElementById("diaryTitle").value =
            selectedDiary.title || "";

        document.getElementById("diaryContent").value =
            selectedDiary.content || "";

        diaryDetail.close();
        diaryEditor.showModal();
    });

document.getElementById("deleteBtn")
    .addEventListener("click", async () => {
        if (!selectedDiary) return;

        const confirmed = confirm(
            "정말 이 일기를 삭제하시겠습니까?"
        );

        if (!confirmed) return;

        try {
            const response = await fetch(
                `/diaries/${selectedDiary.id}`, {
                    method: "DELETE",
                    headers: {
                        "Authorization": `Bearer ${accessToken}`
                    }
                }
            );

            if (handleAuthError(response)) return;

            if (!response.ok) {
                alert("일기를 삭제하지 못했습니다.");
                return;
            }

            diaryDetail.close();
            selectedDiary = null;

            await loadDiaries();

        } catch (error) {
            alert("서버와 통신할 수 없습니다.");
            console.error(error);
        }
    });

document.getElementById("logoutBtn")
    .addEventListener("click", () => {
        sessionStorage.removeItem("accessToken");
        window.location.replace("/");
    });
