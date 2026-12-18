// Hier is de extra Vue-versie van de pagina: Vue houdt de lijst met ritten bij en tekent ze zelf
const { createApp } = Vue;

createApp({
    data() {
        return {
            rides: [],
            riders: [],
            selectedRiderId: null,
            newRiderName: "",
            riderMessage: "",
            rideMessage: "",
            rideForm: { title: "", date: "", meetingPoint: "", difficulty: "EASY" }
        };
    },
    methods: {
        // Haalt de ritten op van de API
        async loadRides() {
            const response = await fetch("/api/rides");
            this.rides = await response.json();
        },

        // Hier haal ik de rijders op en de onthouden/nieuwe rijder wordt gekoze
        async loadRiders(selectId) {
            const response = await fetch("/api/riders");
            this.riders = await response.json();

            const wanted = selectId || localStorage.getItem("riderId");
            const found = this.riders.find(r => String(r.id) === String(wanted));
            if (found) {
                this.selectedRiderId = found.id;
            } else if (this.riders.length > 0) {
                this.selectedRiderId = this.riders[0].id;
            }
            this.saveRider();
        },

        // Onthoud de gekozen rijder in de browser
        saveRider() {
            if (this.selectedRiderId !== null) {
                localStorage.setItem("riderId", this.selectedRiderId);
            }
        },

        // Voegt een nieuwe rijder toe via de API
        async addRider() {
            this.riderMessage = "";
            const response = await fetch("/api/riders", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ name: this.newRiderName })
            });
            const data = await response.json();

            if (response.status === 201) {
                this.newRiderName = "";
                await this.loadRiders(data.id);
            } else {
                this.riderMessage = data.error;
            }
        },

        // Maakt een nieuwe rit aan via de API
        async addRide() {
            this.rideMessage = "";
            if (this.selectedRiderId === null) {
                this.rideMessage = "Choose or add a rider first.";
                return;
            }

            const response = await fetch("/api/rides", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    title: this.rideForm.title,
                    date: this.rideForm.date,
                    meetingPoint: this.rideForm.meetingPoint,
                    difficulty: this.rideForm.difficulty,
                    organizerId: this.selectedRiderId
                })
            });

            if (response.status === 201) {
                this.rideForm.title = "";
                this.rideForm.meetingPoint = "";
                this.loadRides();
            } else {
                try {
                    const data = await response.json();
                    this.rideMessage = data.error;
                } catch (e) {
                    this.rideMessage = "Server error (status " + response.status + ")";
                }
            }
        }
    },
    mounted() {
        this.loadRiders();
        this.loadRides();
    }
}).mount("#app");