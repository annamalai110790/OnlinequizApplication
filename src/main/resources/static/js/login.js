
const loginForm = document.getElementById('loginForm');
const messageElement = document.getElementById('message');

loginForm.addEventListener('submit', function(event) {
   
    event.preventDefault();
    
  
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    
   
    if (username === 'user' && password === 'pass') {
    
        messageElement.textContent = 'Login successful! Redirecting...';
        messageElement.style.color = 'green';
        
    
        const redirectURL = '/dashboard.html'; 
        
        console.log(`Redirecting to ${redirectURL}`);
        
    
        setTimeout(() => {
            window.location.href = redirectURL;
        }, 1000); 
        
    } else {
       
        messageElement.textContent = 'Invalid username or password.';
        messageElement.style.color = 'red';
    }
    
});


function checkAuthAndRedirect() {
    const authToken = localStorage.getItem('authToken');
    
   
    if (!authToken) {
      
        window.location.href = '/login.html'; 
    }
 
}

