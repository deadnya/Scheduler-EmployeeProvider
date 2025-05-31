<!DOCTYPE html>
<html>
<head>
    <title>Employee Details: ${user.getId()!}</title>
    <style>
        body { font-family: Arial, sans-serif; }
        .container { max-width: 800px; margin: 0 auto; }
        .header { background-color: #f0f0f0; padding: 20px; text-align: center; }
        .section { margin-bottom: 20px; border: 1px solid #ddd; padding: 15px; }
        .field { margin-bottom: 10px; }
        .field-label { font-weight: bold; }
        img { max-width: 200px; border-radius: 5px; }
        .missing { color: #999; font-style: italic; }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>
                Employee:
                ${(user.getName().getTitle())!}
                ${(user.getName().getFirst())!}
                ${(user.getName().getLast())!}
                <#if !user.getName()?? || !user.getName().getFirst()?? || !user.getName().getLast()??>
                    <span class="missing">(Name not available)</span>
                </#if>
            </h1>
            <h2>ID: ${user.getId()!}</h2>
        </div>

        <div class="section">
            <h3>Personal Information</h3>
            <div class="field"><span class="field-label">Gender:</span> ${(user.getGender())!"N/A"}</div>
            <div class="field"><span class="field-label">Email:</span> ${(user.getEmail())!"N/A"}</div>
            <div class="field"><span class="field-label">Phone:</span> ${(user.getPhone())!"N/A"}</div>
            <div class="field"><span class="field-label">Cell:</span> ${(user.getCell())!"N/A"}</div>
            <div class="field"><span class="field-label">Nationality:</span> ${(user.getNat())!"N/A"}</div>
        </div>

        <div class="section">
            <h3>Location</h3>
            <div class="field">
                ${(user.getLocation().getStreet().getName())!},
                ${(user.getLocation().getStreet().getNumber())!},
                ${(user.getLocation().getCity())!}
            </div>
            <div class="field">
                ${(user.getLocation().getState())!},
                ${(user.getLocation().getPostcode())!}
            </div>
        </div>

        <div class="section">
            <h3>Account Details</h3>
            <div class="field"><span class="field-label">Username:</span> ${(user.getLogin().getUsername())!"N/A"}</div>
            <div class="field"><span class="field-label">Password:</span> ${(user.getLogin().getPassword())!"N/A"}</div>
            <div class="field">
                <span class="field-label">Roles:</span>
                <#if user.getRoles()??>
                    ${user.getRoles()?join(", ")}
                <#else>
                    <span class="missing">No roles assigned</span>
                </#if>
            </div>
        </div>

        <div class="section">
            <h3>Dates</h3>
            <div class="field">
                <span class="field-label">DOB:</span>
                ${(user.getDob().getDate())!"N/A"}
                (Age ${(user.getDob().getAge())!"N/A"})
            </div>
            <div class="field">
                <span class="field-label">Registered:</span>
                ${(user.getRegistered().getDate())!"N/A"}
                (${(user.getRegistered().getAge())!"N/A"} years ago)
            </div>
        </div>

        <div class="section">
            <h3>Photo</h3>
            <#if user.getPicture()?? && user.getPicture().getLarge()??>
                <img src="${user.getPicture().getLarge()}" alt="Employee Photo">
            <#else>
                <p class="missing">Photo not available</p>
            </#if>
        </div>
    </div>
</body>
</html>