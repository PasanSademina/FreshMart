async function verifyAccount() {
    const verificationcode = document.getElementById("verificationCode").value;

    const verification = {

        verificationcode: verificationcode

    };
    const verificationJson = JSON.stringify(verification);
    const response = await fetch(
            "VerifyAccount",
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


}