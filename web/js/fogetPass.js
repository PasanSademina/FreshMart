function loadData() {
    document.getElementById("NewPassword").disabled = true;
    document.getElementById("verificationCode").disabled = true;
    document.getElementById("btn02").disabled = true;
}

async function submitdata() {
    const email = document.getElementById("email").value;

    console.log(email);

    const fogetpass = {
        email: email
    };

    const fogetpassJson = JSON.stringify(fogetpass);

    try {
        const response = await fetch(
                "Fogetpass",
                {
                    method: "POST",
                    body: fogetpassJson,
                    headers: {
                        "Content-Type": "application/json"
                    }
                }
        );

        if (response.ok) {
            try {
                const json = await response.json();
                if (json.status) {
                    // Disable the email field
                    document.getElementById("email").disabled = true;
                    document.getElementById("btn01").disabled = true;

                    document.getElementById("NewPassword").disabled = false;
                    document.getElementById("verificationCode").disabled = false;
                    document.getElementById("btn02").disabled = false;

                    Swal.fire({
                        icon: 'success',
                        title: 'Reset Link Sent',
                        text: json.message,
                        timer: 3000,
                        showConfirmButton: true
                    });
                } else {
                    Swal.fire({
                        icon: 'error',
                        title: 'Oops...',
                        text: json.message
                    });
                }
            } catch (parseError) {
                Swal.fire({
                    icon: 'error',
                    title: 'Error',
                    text: 'Invalid response from server'
                });
            }
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Network Error',
                text: `Request failed with status: ${response.status}. Please try again.`
            });
        }
    } catch (networkError) {
        Swal.fire({
            icon: 'error',
            title: 'Connection Error',
            text: 'Unable to connect to server. Please check your internet connection and try again.'
        });
    }
}

async function ChangePassword() {
    const newPass = document.getElementById("NewPassword").value;
    const code = document.getElementById("verificationCode").value;
    
    const verification = {

        newPass: newPass,
        code: code

    };
    const verificationJson = JSON.stringify(verification);
    const response = await fetch(
            "ChangePass",
            {
                method: "POST",
                body: verificationJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {

        const json = await response.json();
        if (json.status) {
            window.location = "index.html";
        } else {

            if (json.message === "Email Not Found") {
                window.location = "user-login.html";
            } else {
                
                 Swal.fire({
                    icon: 'success',
                    title: 'Loging Success',
                    text: json.message,
                    timer: 3000,
                    showConfirmButton: true
                });
            }
        }
    } else {
        document.getElementById("message").innerHTML = "Verification Failed. Please Try Again";
         Swal.fire({
                    icon: 'error',
                    title: 'Verification Failed',
                    text: json.message,
                    timer: 3000,
                    showConfirmButton: true
                });
    }
    
    console.log(newPass);
    console.log(code);

}