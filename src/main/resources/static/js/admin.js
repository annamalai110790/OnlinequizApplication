async function confirmDeleteQuiz(quizId) {
    if (!confirm("Are you sure you want to delete this quiz? This action cannot be undone!")) {
        return;
    }

    try {
        const res = await fetch(`/api/admin/quiz/${quizId}`, {
            method: "DELETE",
            headers: { "Content-Type": "application/json" }
        });

        if (res.ok) {
            alert("✅Quiz has been deleted successfully.");
            location.reload();
        } else {
            const txt = await res.text().catch(() => res.statusText);
            alert("Failed to delete quiz: " + txt);
        }
    } catch (err) {
        console.error("Network error:", err);
        alert("Network error while deleting quiz.");
    }
}



//----------------------------------------------
// Success alert after deletion
//----------------------------------------------
const urlParams = new URLSearchParams(window.location.search);
if (urlParams.get("deleted") === "success") {
    Swal.fire({
        icon: "success",
        title: "Deleted!",
        text: "Question has been deleted successfully.",
        timer: 2000,
        showConfirmButton: false
    });
}

//----------------------------------------------
// ADD QUESTION BLOCK
//----------------------------------------------
let questionIndex = 0;

function addQuestionBlock() {

    let block = `
        <div class="card p-3 mt-3 shadow-sm">
            <h5>Question ${questionIndex + 1}</h5>

            <label>Question Text</label>
            <input type="text" class="form-control mb-2" id="q${questionIndex}_question" />

            <div class="row">
                <div class="col-md-3">
                    <label>A</label>
                    <input type="text" class="form-control" id="q${questionIndex}_A" />
                </div>
                <div class="col-md-3">
                    <label>B</label>
                    <input type="text" class="form-control" id="q${questionIndex}_B" />
                </div>
                <div class="col-md-3">
                    <label>C</label>
                    <input type="text" class="form-control" id="q${questionIndex}_C" />
                </div>
                <div class="col-md-3">
                    <label>D</label>
                    <input type="text" class="form-control" id="q${questionIndex}_D" />
                </div>
            </div>

            <label class="mt-2">Correct Answer (A,B,C,D)</label>
            <input type="text" class="form-control w-25" id="q${questionIndex}_correct" />
        </div>
    `;

    document.getElementById("questionContainer")
        .insertAdjacentHTML("beforeend", block);

    questionIndex++;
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


function openCreateQuizForm() {
    document.getElementById("createQuizSection").style.display = "block";
    window.scrollTo(0, 0);
}



//----------------------------------------------
// SAVE OR UPDATE QUIZ
//----------------------------------------------
async function saveQuiz(quizId = null) {
    const quizData = {
        adminId: LOGGED_IN_ADMIN_ID,
        title: document.getElementById("quizTitle").value,
        category: document.getElementById("quizCategory").value,
        description: document.getElementById("quizDescription").value,
        timeLimit: document.getElementById("quizTimeLimit").value,
        questions: []
    };

    // Collect questions
    for (let i = 0; i < questionIndex; i++) {
        const qText = document.getElementById(`q${i}_question`).value;
        if (!qText.trim()) continue;

        quizData.questions.push({
            question: qText,
            optionA: document.getElementById(`q${i}_A`).value,
            optionB: document.getElementById(`q${i}_B`).value,
            optionC: document.getElementById(`q${i}_C`).value,
            optionD: document.getElementById(`q${i}_D`).value,
            correctAnswer: document.getElementById(`q${i}_correct`).value.toUpperCase()
        });
    }

    // Minimum 10 questions validation
    if (quizData.questions.length < 10) {
        Swal.fire({
            icon: "warning",
            title: "Too Few Questions",
            text: `You must add at least 10 questions. Currently: ${quizData.questions.length}.`
        });
        return;
    }

    const url = quizId ? `/api/admin/quiz/${quizId}` : "/api/admin/quiz";
    const method = quizId ? "PUT" : "POST";

    try {
        const response = await fetch(url, {
            method: method,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(quizData)
        });

        if (response.ok) {
            Swal.fire({
                icon: "success",
                title: quizId ? "Quiz Updated!" : "Quiz Created!",
                timer: 1500,
                showConfirmButton: false
            });
            setTimeout(() => location.reload(), 1500);
        } else {
            const txt = await response.text().catch(() => response.statusText);
            Swal.fire("Error", `Failed to save quiz: ${txt}`, "error");
        }
    } catch (err) {
        console.error(err);
        Swal.fire("Error", "Network error while saving quiz.", "error");
    }
}


//----------------------------------------------
// UPDATE SINGLE QUESTION
//----------------------------------------------
    function updateQuestion() {

    const id = document.getElementById("questionId").value;

    const data = {
        question: document.getElementById("question").value,
        optionA: document.getElementById("optionA").value,
        optionB: document.getElementById("optionB").value,
        optionC: document.getElementById("optionC").value,
        optionD: document.getElementById("optionD").value,
        correctAnswer: document.getElementById("correctAnswer").value
    };

    fetch(`/admin/question/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(data)
    })
    .then(res => {
        if (!res.ok) throw new Error("Failed to update question");
        return res.json();
    })
    .then(updated => {

        // ✅ SIMPLE ALERT (NO Swal.fire)
        alert("Question Updated Successfully!");

        // Optional: show details under result div
        document.getElementById("result").innerHTML =
            `<span style='color: green;'>Updated Successfully!</span><br>
             <strong>ID:</strong> ${updated.id}<br>
             <strong>Question:</strong> ${updated.question}<br>
             <strong>A:</strong> ${updated.optionA}<br>
             <strong>B:</strong> ${updated.optionB}<br>
             <strong>C:</strong> ${updated.optionC}<br>
             <strong>D:</strong> ${updated.optionD}<br>
             <strong>Correct:</strong> ${updated.correctAnswer}`;
    })
    .catch(err => {

        // ❌ SIMPLE ERROR ALERT
        alert("Error: " + err.message);

        document.getElementById("result").innerHTML =
            `<span style='color: red;'>Error: ${err.message}</span>`;
    });
}