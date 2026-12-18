// Hier is de extra Vue-versie van de pagina: Vue houdt de lijst met ritten bij en tekent ze zelf
const { createApp } = Vue;

createApp({
    data() {
        return {
            rides: []
        };
    },
    methods: {
        // Haalt de ritten op van de API
        async loadRides() {
            const response = await fetch("/api/rides");
            this.rides = await response.json();
        }
    },
    mounted() {
        this.loadRides();
    }
}).mount("#app");