async function signUp() {
    console.log("ok");

    const first_name = document.getElementById("firstName").value;
    const last_name = document.getElementById("lastName").value;
    const mobile = document.getElementById("mobile").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    
    console.log(first_name);
    console.log(last_name);
    console.log(email);
    console.log(mobile);
    console.log(password);
    
    const user = {
        first_name: first_name,
        last_name:last_name,
        mobile:mobile,
        email:email,
        password:password
    };
    console.log(user);
    const  userJson = JSON.stringify(user);
    const response = await fetch(
        "SignUp",
        {
            method: "POST",
            body:userJson,
            headers:{
                "Content-Type":"application/json"
            }
        }
    );
    if(response.ok){ // success (status code 200 )
        
        const json = await response.json();
        
        if(json.status){
            document.getElementById("message").className="text-successs";
            document.getElementById("message").innerHTML=json.message;
            window.location = "verification.html";
        }else{
            
            document.getElementById("message").innerHTML=json.message;
            //custom message
           // console.log(json.message);
      
        }
        
    }else{
        document.getElementById("message").innerHTML="Registration Failed. Please Try Again";
    }
  
}
