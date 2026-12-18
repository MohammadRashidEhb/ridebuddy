# RideBuddy

This is my Java Advanced short-burst project.
My RideBuddy app helps riders plan motorcycle rides together. A rider creates a ride with a title, date, meeting point and difficulty. Other riders can join or leave a ride, and each ride shows who is going.

## New technologies

- Javalin 7: a Java framework to build a web API
- H2 with JDBC: the database
- Tablesaw: a Java library to make charts
- Vue.js: used for the web page

## About the Vue page

The Vue page is a remake of the plain JavaScript page. 
Because of the limited time, I had to limit the scope fro the Vue part. In order to not break all the other setup/code,
I decided to ligthly implement vue in my project.
Vue is loaded straight into vue.html, so there is no node_modules, no npm install and no build step. 
I also left out extra libraries like axios and used the browser's built-in fetch instead.

## Project parts

- core: the model classes, the database and the DAO classes
- api: the Javalin web server and the web pages
- charts: a separate app that shows a chart of the rides

## Hoe to run

1. Run ApiApp in the api module.
2. Open http://localhost:7070/vue.html in browser. The plain JavaScript version is at http://localhost:7070/.
3. To see the chart, run ChartsApp in the charts module. It can run at the same time as the API.

The database file is created automatically at ~/ridebuddy-data/ridebuddy.

## API endpoints

| GET | /api/rides | List the rides (optional ?difficulty=` and ?date=) |
| POST | /api/rides | Create a ride |
| GET | /api/riders | List the riders |
| POST | /api/riders | Create a rider |
| POST | /api/rides/{id}/participants | Join a ride |
| DELETE | /api/rides/{id}/participants/{riderId} | Leave a ride |
