# BookMyBusTicket (Spring Boot + JSP + JDBC + MySQL)

## Stack
- Spring Boot 3, Java 17, JSP/Servlet (Jakarta), JDBC
- MySQL 8
- Maven WAR build

## Features Implemented
- User register/login/logout
- Admin login and bus management (route, schedule, seats, fare)
- Home page with search and bus listing
- Seat selection with availability lock
- Checkout page with PayU sandbox form
- Payment callback handling (plus local mock success/failure)
- My Bookings page
- Ticket PDF download only for confirmed user bookings

## Setup
1. Create DB schema by running `database/schema.sql` in MySQL.
2. Update DB and PayU values in `src/main/resources/app.properties`.
3. Build: `mvn clean package`.
4. Run locally: `mvn spring-boot:run`.
5. Open `http://localhost:8080/`.

## Azure Deployment (Microsoft Azure App Service)
1. Install Azure CLI and login: `az login`.
2. Set subscription: `az account set --subscription <your-subscription-id>`.
3. Set environment variable in terminal:
	- PowerShell: `$env:AZURE_SUBSCRIPTION_ID="<your-subscription-id>"`
4. Ensure app config in `pom.xml` properties:
	- `azure.appName` (must be globally unique)
	- `azure.group`
	- `azure.region`
5. Deploy using Maven plugin:
	- `mvn -DskipTests azure-webapp:deploy`
6. Set runtime app settings in Azure Portal for DB and PayU:
	- `db.url`, `db.user`, `db.password`, `payu.key`, `payu.salt`

## Spring Boot Entry
- Main class: `src/main/java/com/bookmybus/BookmybusticketApplication.java`
- JSP resolver config: `src/main/resources/application.properties`

## Default Admin
- Username: `admin`
- Password: `admin123`

## Notes
- For full real PayU flow, set valid sandbox key/salt.
- Mock payment links exist on checkout page for local testing.
- Azure deploy uses `azure-webapp-maven-plugin` configured in `pom.xml`.
