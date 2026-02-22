// OPTION SELECTION
function selectOption(box) {
  let parent = box.parentElement;
  parent.querySelectorAll(".option-box").forEach((b) => b.classList.remove("selected-option"));
  box.classList.add("selected-option");

  let input = box.querySelector("input");
  input.checked = true;
}

// TIMER
let countdownInterval;
const pad = (num) => (num < 10 ? "0" + num : num);

document.addEventListener("DOMContentLoaded", () => {
  let quizForm = document.getElementById("quizForm");
  if (!quizForm) return;

  let timeLimit = /*[[${quiz?.timeLimit}]]*/ 0;
  if (!timeLimit || timeLimit <= 0) timeLimit = 10;

  let seconds = timeLimit * 60;
  const timerDisplay = document.getElementById("timer");
  timerDisplay.textContent = `${pad(timeLimit)}:00`;

  countdownInterval = setInterval(() => {
    let min = Math.floor(seconds / 60);
    let sec = seconds % 60;
    timerDisplay.textContent = `${pad(min)}:${pad(sec)}`;

    if (seconds <= 0) {
      clearInterval(countdownInterval);
      submitQuiz(false); // auto submit
    }
    seconds--;
  }, 1000);
});

// SUBMIT QUIZ
function submitQuiz(isManual) {
  if (isManual) clearInterval(countdownInterval);
  else alert("⏳ Time is up! Your quiz is being submitted automatically.");

  let quizId = document.getElementById("quizId").value;
  let userId = document.getElementById("userId").value;

  let answers = [];
  document.querySelectorAll(".questionId").forEach((q) => {
    let qid = q.value;
    let selected = document.querySelector(`input[name='question_${qid}']:checked`);
    if (selected) answers.push({ questionId: qid, selectedOption: selected.value });
  });

  fetch("/api/participant/submit", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ quizId, userId, answers }),
  })
    .then((r) => r.json())
    .then((res) => (window.location.href = "/participant/result"))
    .catch((err) => console.error(err));
}


// start Quiz lost
async function startQuiz(userId, quizId) {
    const response = await fetch(`/participant/startQuiz/${quizId}/user/${userId}`);
    const data = await response.json();

    const quiz = data.quiz;
    const attempt = data.attempt;

    let totalTime = attempt.timeLimit; // seconds
    const timerElement = document.getElementById('timer');
    timerElement.innerText = totalTime;

    const interval = setInterval(() => {
        totalTime--;
        timerElement.innerText = totalTime;

        if (totalTime <= 0) {
            clearInterval(interval);
            alert("Time is up! Quiz will be auto-submitted.");
            document.getElementById('quizForm').submit();
        }
    }, 1000);


}


// Profile Dropdown Logic
document.getElementById('profileLink').addEventListener('click', function(e) {
  e.preventDefault();

  const dropdown = document.getElementById('profileDropdownContent');
  
  // Toggle dropdown visibility
  if (dropdown.style.display === 'block') {
    dropdown.style.display = 'none';
    return;
  }

  const userId = document.getElementById('user-info').dataset.userId;

  fetch(`/api/users/my-profile/${userId}`)
    .then(res => res.json())
    .then(result => {
      // Fill profile details
      document.getElementById('userId').innerText = result.id;
      document.getElementById('userName').innerText = result.fullName;
      document.getElementById('userEmail').innerText = result.email;
      document.getElementById('userRole').innerText = result.role;

      // Show dropdown
      dropdown.style.display = 'block';
    })
    .catch(err => console.error(err));
}); 

const quizId = /*[[${quizId}]]*/ 0;
const adminId = /*[[${loggedInUserId}]]*/ 0;

fetch(`/api/admin/quiz/${quizId}/participants?userId=${adminId}`)
    .then(res => res.json())
    .then(data => {
        console.log(data);
        loadParticipants(data);
    })
    .catch(err => console.error(err));

function loadParticipants(list) {
    const table = document.getElementById("participantBody");
    table.innerHTML = "";

    if (!Array.isArray(list)) {
        table.innerHTML = "<tr><td colspan='4'>No participants yet</td></tr>";
        return;
    }

    list.forEach((p, index) => {
        table.innerHTML += `
            <tr>
                <td>${index + 1}</td>
                <td>${p.userName}</td>
                <td>${p.score}</td>
                <td>${p.submittedAt}</td>
            </tr>
        `;
    });
}

// Attempts Section
function openAttemptSection() {
    window.location.href = "/participant/attempts";
}
