// Wait for Swagger UI to be fully loaded
window.addEventListener('load', function() {
    // Give more time for Swagger UI to initialize completely
    setTimeout(function() {
      console.log('Swagger UI custom script initialized');
      
      // Intercept XMLHttpRequest for broader compatibility
      const originalXHROpen = XMLHttpRequest.prototype.open;
      XMLHttpRequest.prototype.open = function() {
        const url = arguments[1];
        const method = arguments[0];
        
        this.addEventListener('load', function() {
          try {
            if (typeof url === 'string' && 
                url.includes('/api/v1/account/auth/login') && 
                this.status === 200) {
              
              console.log('Login response detected');
              const responseData = JSON.parse(this.responseText);
              
              // Try different paths to find the token
              let accessToken = null;
              if (responseData.data && responseData.data.accessToken) {
                accessToken = responseData.data.accessToken;
              } else if (responseData.accessToken) {
                accessToken = responseData.accessToken;
              } else if (responseData.token) {
                accessToken = responseData.token;
              }
              
              if (accessToken) {
                console.log('Token found in response');
                
                // Add Bearer prefix if needed
                const tokenWithPrefix = accessToken.startsWith('Bearer ') 
                  ? accessToken 
                  : 'Bearer ' + accessToken;
                
                // Use a longer timeout to ensure UI is ready
                setTimeout(applyToken, 1000, tokenWithPrefix);
              }
            }
          } catch (e) {
            console.error('Error processing login response:', e);
          }
        });
        
        originalXHROpen.apply(this, arguments);
      };
      
      // Also intercept fetch
      const originalFetch = window.fetch;
      window.fetch = async function() {
        const url = arguments[0];
        const response = await originalFetch.apply(this, arguments);
        
        try {
          if (typeof url === 'string' && url.includes('/api/v1/account/auth/login')) {
            console.log('Login fetch detected');
            const clonedResponse = response.clone();
            const contentType = response.headers.get('content-type');
            
            if (contentType && contentType.includes('application/json')) {
              const data = await clonedResponse.json();
              
              // Try multiple possible token locations
              let accessToken = null;
              if (data.data && data.data.accessToken) {
                accessToken = data.data.accessToken;
              } else if (data.accessToken) {
                accessToken = data.accessToken;
              } else if (data.token) {
                accessToken = data.token;
              }
              
              if (accessToken) {
                console.log('Token found in fetch response');
                const tokenWithPrefix = accessToken.startsWith('Bearer ') 
                  ? accessToken 
                  : 'Bearer ' + accessToken;
                
                setTimeout(applyToken, 1000, tokenWithPrefix);
              }
            }
          }
        } catch (e) {
          console.error('Error processing fetch response:', e);
        }
        
        return response;
      };
      
      function applyToken(token) {
        console.log('Applying token to Swagger UI');
        
        // Find and click the authorize button
        const authorizeBtn = document.querySelector('.swagger-ui .auth-wrapper .authorize');
        if (authorizeBtn) {
          authorizeBtn.click();
          console.log('Clicked authorize button');
          
          // Give time for the modal to open
          setTimeout(() => {
            // Try different selectors for the token input
            let tokenInput = document.querySelector('.swagger-ui .auth-container input');
            if (!tokenInput) tokenInput = document.querySelector('.swagger-ui input[type="text"]');
            
            if (tokenInput) {
              console.log('Found token input field');
              tokenInput.value = token;
              
              // Trigger input event for React-based UIs
              const event = new Event('input', { bubbles: true });
              tokenInput.dispatchEvent(event);
              
              // Find authorize button - try multiple selectors
              const authBtns = document.querySelectorAll('.swagger-ui .auth-btn-wrapper button');
              let authBtn = null;
              
              for (let btn of authBtns) {
                if (btn.textContent.toLowerCase().includes('authorize')) {
                  authBtn = btn;
                  break;
                }
              }
              
              if (authBtn) {
                console.log('Found and clicking modal authorize button');
                authBtn.click();
                
                // Close the modal
                setTimeout(() => {
                  const closeBtn = document.querySelector('.swagger-ui .dialog-ux .close-modal');
                  if (closeBtn) {
                    console.log('Closing modal');
                    closeBtn.click();
                  }
                }, 500);
              } else {
                console.error('Could not find authorize button in modal');
              }
            } else {
              console.error('Could not find token input field');
            }
          }, 500);
        } else {
          console.error('Could not find authorize button');
        }
      }
      
    }, 1500);
  });