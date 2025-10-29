// Test backend connection
async function testBackend() {
    const resultDiv = document.getElementById('api-result');
    
    try {
        const response = await fetch('http://localhost:8080/');
        if (response.ok) {
            const data = await response.text();
            resultDiv.innerHTML = `<strong>Success:</strong> ${data}`;
            resultDiv.className = 'success';
        } else {
            throw new Error(`HTTP ${response.status}`);
        }
    } catch (error) {
        resultDiv.innerHTML = `<strong>Error:</strong> Unable to connect to backend - ${error.message}`;
        resultDiv.className = 'error';
    }
}

// Test backend connection on page load
document.addEventListener('DOMContentLoaded', function() {
    setTimeout(testBackend, 1000); // Wait a bit for backend to start
});