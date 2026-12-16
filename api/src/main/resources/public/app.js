// Hier haal ik de ritten op v/d API en toon ze op de pagina
async function loadRides() {
    const response = await fetch("/api/rides");
    const rides = await response.json();

    const container = document.getElementById("rides");
    container.innerHTML = "";

    if(rides.length === 0) {
        container.textContent = "No rides yet";
        return;
    }

    for(const ride of rides) {
        const card = document.createElement("div");
        card.className = "ride";

        const title = document.createElement("h3");
        title.textContent = ride.title;

        const info = document.createElement("p");
        info.textContent = ride.date + " - " + ride.meetingPoint + " - " + ride.difficulty;

        const people = document.createElement("p");
        people.textContent = ride.participants.length === 0
            ? "Nobody has joined yet."
            : " Going " + ride.participants.join(",");

        const joinButton = document.createElement("button");
        joinButton.textContent = "Join";
        joinButton.addEventListener("click", () => changeParticipation(ride.id, "join"));

        const leaveButton = document.createElement("button");
        leaveButton.textContent = "Leave";
        leaveButton.addEventListener("click", () => changeParticipation(ride.id, "leave"));

        card.append(title, info, people, joinButton, leaveButton);
        container.appendChild(card);
    }
}

// Hir haal ik de rijders op en vul de keuzelijst
async function loadRiders(selectId) {
    const response = await fetch("/api/riders");
    const riders = await response.json();

    const select = document.getElementById("rider-select");
    select.innerHTML = "";

    for (const rider of riders) {
        const option = document.createElement("option");
        option.value = rider.id;
        option.textContent = rider.name;
        select.appendChild(option);
    }

    // Onthoud de keuze van de gebruiker in de browser
    const wanted = selectId || localStorage.getItem("riderId");
    if (wanted && riders.some(r => String(r.id) === String(wanted))) {
        select.value = wanted;
    }
    if (select.value) {
        localStorage.setItem("riderId", select.value);
    }
}

// Geeft de id van de gekozen rijder terug
function currentRiderId() {
    const value = document.getElementById("rider-select").value;
    return value ? Number(value) : null;
}

document.getElementById("rider-select").addEventListener("change", () => {
    localStorage.setItem("riderId", document.getElementById("rider-select").value);
});

// Voegt een nieuwe rijder toe via de API
document.getElementById("add-rider-button").addEventListener("click", async () => {
    const input = document.getElementById("new-rider-name");
    const message = document.getElementById("rider-message");
    message.textContent = "";

    const response = await fetch("/api/riders", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: input.value })
    });
    const data = await response.json();

    if (response.status === 201) {
        input.value = "";
        await loadRiders(data.id);
    } else {
        message.textContent = data.error;
    }
});

// Hier maak ik een nieuwe rit aan via de API
document.getElementById("add-ride-button").addEventListener("click", async () => {
    const message = document.getElementById("ride-message");
    message.textContent = "";

    const organizerId = currentRiderId();
    if (organizerId === null) {
        message.textContent = "Choose or add a rider first.";
        return;
    }

    const response = await fetch("/api/rides", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            title: document.getElementById("ride-title").value,
            date: document.getElementById("ride-date").value,
            meetingPoint: document.getElementById("ride-meeting").value,
            difficulty: document.getElementById("ride-difficulty").value,
            organizerId: organizerId
        })
    });

    if (response.status === 201) {
        document.getElementById("ride-title").value = "";
        document.getElementById("ride-meeting").value = "";
        loadRides();
    } else {
        const data = await response.json();
        message.textContent = data.error;
    }
});

// hier meld ik de gekozen rijder aan of af voor een rit
async function changeParticipation(rideId, action) {
    const message = document.getElementById("join-message");
    message.textContent = "";

    const riderId = currentRiderId();
    if (riderId === null) {
        message.textContent = "Choose or add a rider first.";
        return;
    }

    let response;
    if (action === "join") {
        response = await fetch("/api/rides/" + rideId + "/participants", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ riderId: riderId })
        });
    } else {
        response = await fetch("/api/rides/" + rideId + "/participants/" + riderId, {
            method: "DELETE"
        });
    }

    // 201 = aangemeld, 204 = afgemeld, de rest is een fout
    if (response.status !== 201 && response.status !== 204) {
        const data = await response.json();
        message.textContent = data.error;
    }
    loadRides();
}
loadRiders();
loadRides();