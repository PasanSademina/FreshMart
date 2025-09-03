async function loadData() {
    //const response = await fetch("Profile");
    console.log("oke11");
    getUserData();
    getCityData();
    disableEmailField();

}

function disableEmailField() {
    const emailField = document.getElementById("email");
   
    if (emailField) {
        emailField.readOnly = true;
        emailField.style.backgroundColor = "#f0f0f0"; // Optional: greyed-out look
        emailField.style.cursor = "not-allowed";       // Optional: pointer change
    }
    
}

async function getUserData() {
    try {
        const response = await fetch("Profile");

        if (!response.ok) {
            throw new Error("Failed to fetch user data");
        }

        const json = await response.json();
        console.log(json);

        const addressList = json.addressList || [];
        const address = addressList[0] || {};

        // Set basic user information
        document.getElementById("firstName").value = json.firstName || "";
        document.getElementById("lastName").value = json.lastName || "";
        document.getElementById("email").value = json.email || "";
        document.getElementById("mobile").value = json.mobile || "";
        document.getElementById("since").value = json.since || "";

        // Set address-related input fields
        document.getElementById("address").value = address.street_address || "";
        document.getElementById("state").value = address.state?.trim() || "";
        document.getElementById("zipcode").value = address.postalCode || "";
        
        //document.getElementById("city").value = address.city?.name || "";
        document.getElementById("city").value = address.city?.id || "";

        // Optional: output full address list in UI
        

        // Display in address summary section
        document.getElementById("addName").innerHTML = `${json.firstName} ${json.lastName}`;
//        document.getElementById("addEmail").innerHTML = `Email: ${json.email}`;
//        document.getElementById("contact").innerHTML = `Phone: ${json.mobile}`;

    } catch (error) {
        window.location.href = "user-login.html";
       
    }
}



async function getCityData() {
    console.log("city ok ");
    const response = await fetch("CityData");


    if (response.ok) {
        const json = await response.json();
        const citySelect = document.getElementById("city");

        json.forEach(city => {
            let option = document.createElement("option");
            option.innerHTML = city.name;
            option.value = city.id;
            citySelect.appendChild(option);
        });

    }
}

async function saveChanges() {

    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const address = document.getElementById("address").value;
    const state = document.getElementById("state").value;
    const zipcode = document.getElementById("zipcode").value;
    const  city = document.getElementById("city").value;
    const currentPassword = document.getElementById("currentPassword").value;
    const newPassword = document.getElementById("newPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    const userDataObject = {
        firstName: firstName,
        lastName: lastName,
        address: address,
        state: state,
        zipcode: zipcode,
        city: city,
        currentPassword: currentPassword,
        newPassword: newPassword,
        confirmPassword: confirmPassword
    };

    const userDataJson = JSON.stringify(userDataObject);


    const response = await fetch(
            "Profile", {
                method: "PUT",
                body: userDataJson,
                headers: {
                    "Content-Type": "application/json"
                }

            }
    );

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            Swal.fire({
                icon: 'success',
                title: 'Profile Updated',
                text: json.message,
                timer: 3000,
                showConfirmButton: true
            });
            loadData();
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Oops...',
               text: json.message
            });
            loadData();
        }
    } else {
        Swal.fire({
            icon: 'error',
            title: 'Network Error',
            text: 'Failed to Update Profile. Please try again.',
        });
        loadData();
    }



}