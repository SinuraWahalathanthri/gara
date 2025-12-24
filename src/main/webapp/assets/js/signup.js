async function signup() {
    let email = document.getElementById("email").value.trim();
    let emailConfirmation = document.getElementById("emailConfirmation").value.trim();
    let firstName = document.getElementById("firstName").value.trim();
    let lastName = document.getElementById("lastName").value.trim();
    let password = document.getElementById("password").value;
    let confirmPassword = document.getElementById("confirmPassword").value;
    let consent = document.getElementById("consent").checked;

    if (!email || !emailConfirmation || !firstName || !lastName || !password || !confirmPassword) {
        Notiflix.Notify.failure("Please fill in all mandatory fields.");
        return;
    }

    if (email !== emailConfirmation) {
        Notiflix.Notify.failure("Email and Email Confirmation do not match.");
        return;
    }

    if (password !== confirmPassword) {
        Notiflix.Notify.failure("Password and Confirm Password do not match.");
        return;
    }

    if (!consent) {
        Notiflix.Notify.failure("You must consent to receive communications to continue.");
        return;
    }

    const user = {
        firstName: firstName,
        lastName: lastName,
        email: email,
        password: password
    };

    try {
        Notiflix.Loading.pulse("Creating your account...", {
            svgColor: "#222"
        });

        const response = await fetch("api/users", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(user)
        });


        if (response.ok) {
            Notiflix.Loading.remove();
            const data = await response.json();
            if (data.status) {
                console.log(data.status);
                console.log(data.uId);
                console.log(data.eMail);
                Notiflix.Report.success(
                    "GA•RA Jewelry",
                    data.message,
                    "Continue"
                );
            }else{
                Notiflix.Notify.failure(data.message);
            }

        } else {
            Notiflix.Notify.failure(data.message || "Account creation failed.");
        }

    } catch (error) {
        Notiflix.Loading.remove();
        Notiflix.Notify.failure("Server error. Please try again later.");
        console.error(error);
    }
}