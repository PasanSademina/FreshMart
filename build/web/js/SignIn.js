async function signIn() {

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;



    const signIn = {
        email: email,
        password: password
    };

    const signInJson = JSON.stringify(signIn);

    const response = await fetch(
            "SignIn",
            {
                method: "POST",
                body: signInJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );


    if (response.ok) {

        const json = await response.json();
        if (json.status) {
            if (json.message === "1") {

                window.location = "verify-account.html";

            } else if (json.message === "3"){
                window.location = "AdminPanel.html";
                
            }else {
                window.location = "index.html";
                Swal.fire({
                    icon: 'success',
                    title: 'Loging Success',
                    text: json.message,
                    timer: 3000,
                    showConfirmButton: true
                });
            }
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Oops...',
                text: json.message,
            });
        }

    } else {
        document.getElementById("message").innerHTML = "Sign In Failed. Please Try Again";
        Swal.fire({
            icon: 'error',
            title: 'Oops...',
            text: 'Sign In Failed. Please Try Again',
        });

    }
}

