1. cd frontend
2. npm run dev

//comprobar que corre en ec2
3. Invoke-RestMethod "http://18.214.179.43:8081/api/productos"
Test-NetConnection 18.214.179.43 -Port 8082