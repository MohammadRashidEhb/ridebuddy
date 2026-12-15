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

        card.append(title, info, people);
        container.appendChild(card);
    }
}

loadRides();