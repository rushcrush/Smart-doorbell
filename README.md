
How​‍​‌‍​‍‌​‍​‌‍​‍‌ to Run 

From IDE: 

run the folder as a project

From JAR: 

Create a runnable JAR with resources included (bell.wav). 

The JAR can be run with: 

java -jar SmartDoorbellApp.jar 

Email Setup 

The application is capable of sending an email notification if someone "rings" the doorbell. To allow this, you have to use a Gmail account with an App Password (not your regular Gmail password). 

Steps: 

1. Open Google Account → Security → App Passwords. 

2. Generate a new App Password for Mail → Other (Custom Name), e.g., "SmartDoorbell." 

Make the following environment variables be set in your system: 

SENDER_EMAIL=<your_gmail_address>
APP_PASSWORD=<generated_app_password>
RECEIVER_EMAIL=<recipient_email_address>



Restart the application to read these environment variables.

Notes: 

The email functionality will not be available if the environment variables are not set correctly. 

Emails are sent through Gmail SMTP (smtp.gmail.com) using TLS on port 587. 

In case, you decide not to use email; the application can still be run — all other features (bell sound, keyboard, log window) are available. 

How to Use 

Press the bell button. 

The text input and keyboard will be displayed. 

Use the on-screen keyboard to enter the visitor’s name. 

Press Send: 

The log window looks like Visitor name + timestamp and is saved to doorbell_log.txt. 

The bell sound is played. 

Optional: if configured, an email notification is ​‍​‌‍​‍‌​‍​‌‍​‍‌sent. 
