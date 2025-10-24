const backendUrl = "http://localhost:8080/expenses"; // Change to your backend URL if hosted

// Add new expense
document.getElementById("expenseForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const expense = {
        amount: parseFloat(document.getElementById("amount").value),
        category: document.getElementById("category").value,
        description: document.getElementById("description").value,
        date: document.getElementById("date").value
    };

    try {
        const response = await fetch(backendUrl, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(expense)
        });

        if (!response.ok) throw new Error("Failed to add expense");

        // Clear form
        document.getElementById("expenseForm").reset();

        // Refresh the list
        loadExpenses();
    } catch (err) {
        alert("Error: " + err.message);
    }
});

// Load expenses from backend
async function loadExpenses() {
    try {
        const response = await fetch(backendUrl);
        if (!response.ok) throw new Error("Failed to fetch expenses");

        const expenses = await response.json();
        const list = document.getElementById("expensesList");
        list.innerHTML = "";

        expenses.forEach(exp => {
            const li = document.createElement("li");
            li.textContent = `${exp.amount} - ${exp.category} - ${exp.description} - ${exp.date}`;
            list.appendChild(li);
        });
    } catch (err) {
        console.error(err);
    }
}

// Load expenses on page load
loadExpenses();
