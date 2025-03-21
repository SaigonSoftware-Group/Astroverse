// Wait for Swagger UI to be fully loaded
window.addEventListener("load", function () {
  // Give Swagger UI time to initialize
  setTimeout(function () {
    // Hook into Swagger UI's request system
    const originalFetch = window.fetch;

    window.fetch = async function (...args) {
      const response = await originalFetch(...args);

      // Clone the response to read it without consuming it
      const clonedResponse = response.clone();

      try {
        // Check if this is a login request
        const url = args[0];
        if (
          typeof url === "string" &&
          url.includes("/api/v1/account/auth/login")
        ) {
          const contentType = response.headers.get("content-type");
          if (contentType && contentType.includes("application/json")) {
            const data = await clonedResponse.json();

            // Extract token from response - adjust path according to your response structure
            const accessToken = data?.data?.accessToken;

            if (accessToken) {
              console.log("Token extracted successfully");

              // Find and click the authorize button
              setTimeout(() => {
                const authorizeBtn = document.querySelector(
                  ".swagger-ui .auth-wrapper .authorize"
                );
                if (authorizeBtn) authorizeBtn.click();

                // Fill in the token
                setTimeout(() => {
                  const tokenInput = document.querySelector(
                    ".swagger-ui .auth-container input"
                  );
                  if (tokenInput) {
                    tokenInput.value = accessToken;

                    // Click the authorize button inside the modal
                    const authorizeSubmitBtn = document.querySelector(
                      ".swagger-ui .auth-btn-wrapper .authorize"
                    );
                    if (authorizeSubmitBtn) authorizeSubmitBtn.click();

                    // Close the modal
                    setTimeout(() => {
                      const closeBtn = document.querySelector(
                        ".swagger-ui .dialog-ux .close-modal"
                      );
                      if (closeBtn) closeBtn.click();
                    }, 500);
                  }
                }, 500);
              }, 500);
            }
          }
        }
      } catch (e) {
        console.error("Error processing auth response", e);
      }

      return response;
    };
  }, 1000);
});
