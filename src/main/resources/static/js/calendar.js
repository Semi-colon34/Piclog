
const calendarGrid = document.getElementById("calendarGrid");
const calendarTitle = document.getElementById("calendarTitle");
const calendarView = document.getElementById("calendarView");
const calendarViewBtn = document.getElementById("calendarViewBtn");
const listViewBtn = document.getElementById("listViewBtn");

// 현재 날짜 및 선택 날짜
const today = new Date();
let selectedDate = new Date(today);

// 현재 표시 중인 월
let currentMonth = new Date(today);
currentMonth.setDate(1);

// 두 날짜의 일치 여부 확인
function isSameDate(date1, date2) {
    return date1.getFullYear() === date2.getFullYear()
        && date1.getMonth() === date2.getMonth()
        && date1.getDate() === date2.getDate();
}

// 월간 캘린더 렌더링
function renderCalendar() {
    const year = currentMonth.getFullYear();
    const month = currentMonth.getMonth();

    const firstDay = new Date(year, month, 1).getDay();
    const lastDate = new Date(year, month + 1, 0).getDate();
    const prevLastDate = new Date(year, month, 0).getDate();

    calendarTitle.textContent = `${year}년 ${month + 1}월`;

    calendarGrid.replaceChildren();

    // 이전 달 날짜 표시
    for (let i = 0; i < firstDay; i++) {
        const cell = document.createElement("div");
        cell.className = "calendar-cell empty";

        const dayNumber = document.createElement("span");
        dayNumber.className = "calendar-day";
        dayNumber.textContent = prevLastDate - firstDay + i + 1;

        cell.appendChild(dayNumber);
        calendarGrid.appendChild(cell);
    }

    // 현재 달 날짜 표시
    for (let day = 1; day <= lastDate; day++) {
        const cellDate = new Date(year, month, day);
        const dateString = `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;

        const diary = diaryData.find(item => item.date === dateString);

        const cell = document.createElement("button");
        cell.type = "button";
        cell.className = "calendar-cell";

        const isSelected = isSameDate(cellDate, selectedDate);

        cell.classList.toggle("selected", isSelected);
        cell.setAttribute("aria-pressed", isSelected);
        cell.setAttribute(
            "aria-label",
            `${year}년 ${month + 1}월 ${day}일`
        );

        const dayNumber = document.createElement("span");
        dayNumber.className = "calendar-day";
        dayNumber.textContent = day;

        // 날짜 선택 및 일기 상세 조회
        cell.addEventListener("click", () => {
            selectedDate = cellDate;

            calendarGrid.querySelectorAll("button.calendar-cell")
                .forEach(dateCell => {
                    const selected = dateCell === cell;

                    dateCell.classList.toggle("selected", selected);
                    dateCell.setAttribute("aria-pressed", selected);
                });

            if (diary) {
                loadDiaryDetail(diary.id);
            }
        });
        cell.appendChild(dayNumber);

        if (diary) {
            const diaryTitle = document.createElement("span");
            diaryTitle.className = "calendar-diary-title";
            diaryTitle.textContent = diary.title || "제목 없는 일기";

            cell.appendChild(diaryTitle);
        }

        calendarGrid.appendChild(cell);
    }

    // 다음 달 날짜 표시
    const remaining = (7 - (firstDay + lastDate) % 7) % 7;

    for (let i = 0; i < remaining; i++) {
        const cell = document.createElement("div");
        cell.className = "calendar-cell empty";

        const dayNumber = document.createElement("span");
        dayNumber.className = "calendar-day";
        dayNumber.textContent = i + 1;

        cell.appendChild(dayNumber);
        calendarGrid.appendChild(cell);
    }
}

// 이전 달 이동
document.getElementById("prevMonthBtn")
    .addEventListener("click", () => {
        currentMonth.setMonth(currentMonth.getMonth() - 1);
        renderCalendar();
    });

// 다음 달 이동
document.getElementById("nextMonthBtn")
    .addEventListener("click", () => {
        currentMonth.setMonth(currentMonth.getMonth() + 1);
        renderCalendar();
    });

// 캘린더 및 목록 보기 전환
function switchView(view) {
    const isCalendar = view === "calendar";

    calendarView.hidden = !isCalendar;
    diaryList.hidden = isCalendar;

    calendarViewBtn.classList.toggle("active", isCalendar);
    listViewBtn.classList.toggle("active", !isCalendar);

    calendarViewBtn.setAttribute("aria-pressed", isCalendar);
    listViewBtn.setAttribute("aria-pressed", !isCalendar);
}

calendarViewBtn.addEventListener("click", () => {
    switchView("calendar");
});

listViewBtn.addEventListener("click", () => {
    switchView("list");
});

// 초기 캘린더 출력
renderCalendar();
