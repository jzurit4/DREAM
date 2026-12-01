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

//levantar desde consola EC2

//productos
cd ~/DREAM/backend && nohup java -jar target/backend-0.0.1-SNAPSHOT.jar --server.port=8081 --app.cors.allowed-origins=http://localhost:5173 >/tmp/pzdream-productos.log 2>&1 &
//autenticacion 
cd ~/DREAM/backend/auth-service && APP_JWT_SECRET="$(openssl rand -base64 48)" nohup java -jar target/auth-service-0.0.1-SNAPSHOT.jar --server.port=8082 --app.cors.allowed-origins=http://localhost:5173 >/tmp/pzdream-auth.log 2>&1 &

//comprobar que corre en ec2
3. Invoke-RestMethod "http://18.214.179.43:8081/api/productos"
Test-NetConnection 18.214.179.43 -Port 8082

//verificar token
const sesion = JSON.parse(localStorage.getItem('pz_session'));
console.log('Usuario:', sesion?.user);
console.log('Token:', sesion?.token);