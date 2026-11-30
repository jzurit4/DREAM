//correr test
cd ".\backend"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.port=8183 -Dapp.cors.allowed-origins=http://localhost:9877"

cd ".\backend\auth-service"
..\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Dserver.port=8184 -Dapp.cors.allowed-origins=http://localhost:9877"

cd ".\frontend"
npm run test:backend

//inicio local

//productos
cd ".\backend"
.\mvnw.cmd spring-boot:run

//autenticacion
cd ".\backend\auth-service"
..\mvnw.cmd spring-boot:run

//solo EC2
1. cd frontend
2. npm run dev

//comprobar que corre en ec2
3. Invoke-RestMethod "http://18.214.179.43:8081/api/productos"
Test-NetConnection 18.214.179.43 -Port 8082