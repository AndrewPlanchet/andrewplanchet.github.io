# Andrew Planchet's Portfolio

**Professional Self-Assesment** 
<br>
<br>
Hello, thank you for taking the time to consider my work and look into my development process.
<br>
<br>
In this project the biggest strength I have shown is a security mindset and design decisions. In my program I made a cryptography class in order to secure with encryption people’s phone numbers and put that encrypted phone number into the database. Then when the phone is needed it is decrypted and utilized in the messaging system that is used when a user reaches their goal weight. The password because it is not ever needed to be utilized by the app in the same way is simply hashed once it is being entered and remains hashed to keep the account secure. Keeping a security mindset is important in the professional programming so I am happy to be able to show off the solutions I found in my app to build up security. 
<br>
<br>
While making the app I was working on code that I had made many months previously, so it was almost like working on code that I did not write and instead working with another person’s code. I then had to update the entire app the biggest instance of me working with the code came with the messenger helper that was in a near complete state but needed to be updated to adjust for the security and to send messages to the actual phone numbers and to have an added token that determined if the person had accepted or rejected the messages when they first opened the app. In a similar fashion I had worked on an instructor’s environment that was almost like a home-made C++ blender and I was able to work within this environment to build a designed scene with the tools and functions provided this proves I can work within other environments and not just my own code. 
<br>
<br>
The blender project can be found here: [Blender Project CS-330](https://github.com/AndrewPlanchet/CS-330/blob/main/7-1_FinalProject.zip)
<br>
<br>
I want to be a software developer that will mainly be writing code and creating the applications following the plans made. For this app I made the designs, but I also brought them to life through coding the entire application. One area that I was super happy with how the design came to life while I coded it was the weight list on the main page having each item be a button and still keep its format and function properly to bring the user to the correct day and display the daily log. This was a one to one from the design and looked better than I even imagined when designing. 
<br>
<br>
When it comes to my skills working with a team and communicating with stakeholders this whole program has been good at getting me to work with others in mind. While this project was completed by me and me alone my instructor acted like a team member and a stakeholder giving critiques on the work and providing ideas while also needing updates and simplified explanations in cases where I needed to explain how the code was upgraded. 
I have gained a new strength in how I view data structures learning the true importance of picking the right one for the job as it heavily constricts the functionality of a project or function. I have learned how to work within the constraints and manipulate data in different data structures and can confidently work with any number in many different applications. The same goes for algorithms. I have grown a stronger skill in creating and utilizing algorithms to get jobs done inside the code and understanding when and where they should be used to maximize efficiency while minimizing the time cost. 

<br>
<br>
<br>

**Code Review** 
<br>

<iframe width="560" height="315" src="https://www.youtube.com/embed/V52qn63k2VU" title="Code Review" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe>


<br>
<br>
<br>

**Link to the portfolio with the Application Files:** [Mobile App Code](https://github.com/AndrewPlanchet/andrewplanchet.github.io/tree/main/MobileAppWeighToGo)
<br> 
<br>
**Link to the portfolio with the original Application Files:** [Original Mobile App Code](https://github.com/AndrewPlanchet/andrewplanchet.github.io/tree/main/Mobile2AppWeighToGo%20Original/Mobile2App)

<br>
<br>
<br>

**Artifact Narrative**

<br>
This app was originally made for the CS-360 Mobile Architect & Programming final project. It is a weight tracker app that allows users to enter a goal weight and current weights and sends a message notification when they reach that goal. This app was the first one that I completely made from start to finish so it is personally important to me it also has many design and programming flaws that I wished to fix up and improve. It had all three categories needing improvement from the database to data structures and the fore-mentioned design and coding flaws. 
<br>
<br>
For the functionality I upgraded the full app to include new sign up that has the user enter a phone number and height that are then used in the improved message system that now messages the user instead of a test number like it once did. The app has been given a step and calorie tracker that track the users’ steps and use the weight and height to calculate the calories burned. There is also the new daily log that keeps track of each day’s weight steps and calories that can be accessed by tapping that day’s weight log. All of these upgrades required a better database and new data structure. The new structure would be a hash map using the username as the key that holds the unchanging stable information such as username, password, height, and phone number. In order to preserve privacy and to keep a security mindset the password and Phone number are kept encrypted while in the database for the password this means a permeant hash, but the phone number is encrypted then decrypted when it needs to be used. The inner tree map holds changing data using the date as the key in order to support the daily log. This tree holds the date, the weight, the steps, and calories and displays them using the date as the key to find the correct weight log. Another big improvement was adding commenting documentation to all the code to make it more readable and quickly understandable. 
<br>
<br>
These updates hit a most of the course outcomes: 
<br>
<br>
1.Design and evaluate computing solutions that solve a given problem using algorithmic principles and computer science practices and standards appropriate to its solution while managing the trade-offs involved in design choices.
<br>
<br>
This was done by recreating the data structure of the database and making it an outer hash map and an inner search tree. Along with this an algorithm was used to calculate calories burned using the user’s height, weight, and steps. The main purpose of this was to allow for the Daily log that would display daily stats held by the inner tree which was found by searching through the outer hash map to get the user then down the tree to get the date.
<br> 
<br>
<br>
<br>
2.Demonstrate an ability to use well-founded and innovative techniques, skills, and tools in computing practices for the purpose of implementing computer solutions that deliver value and accomplish industry-specific goals.
<br>
<br>
The entire upgrade from the new step counter to the updated database and improved messaging function all go to demonstrate this. The app has been upgraded significantly using computer tools and techniques to increase its functionality to be a fully-fledged app instead of the beginning creation of a student learning how to work with mobile apps. 
<br>
<br>
<br>
<br>
3.Develop a security mindset that anticipates adversarial exploits in software architecture and designs to expose potential vulnerabilities, mitigate design flaws, and ensure privacy and enhanced security of data and resources.
<br>
<br>
I worked with encryption and decryption to store private information such as passwords and phone numbers. The passwords are simply hashed and stored in the database while the phone numbers need to be encrypted but then decrypted for future use. This was implemented into the code so that when the data is at rest it is encrypted and kept safe even with a database breach.
<br>
<br>
<br>
<br>
4.Employ strategies for building collaborative environments that enable diverse audiences to support organizational decision-making in the field of computer science.  
<br>
<br>
The comments I added allow for people to more easily understand and look at and change the code. It makes changing different functionality easier and other people can understand my thought process better as I explain the code with the comments. As I worked on the code after a long while and it had minimal comments it felt like working on another person’s code and the comments were the difference between reading the entire function to figure out what it did to reading a sentence or comment and understanding.
<br>  
<br>
<br>
The upgrades to the application have met the course outcomes that I planned and even surpassed my expectations for how it ended up turning out. I am incredibly happy with the step tracker. In terms of difficulty the step tracker was the biggest because it required me to work with the sensor manager which is a pretty complex tool and getting it functioning within the code in a way I wanted was a long process that took a lot of learning how to manipulate it and get it to function how I wanted. It took me making the design a simple text explaining it needed to be activated in the end to get its permission through without needing a whole new page or button on a different page. I gained a new appreciation for the documentation I found that areas I had commented made making improvements way easier and places I didn’t, took much longer to find the areas that needed improvement so going through and making sure to add documentation I think will make the next improvements much simpler. For upgrading the data base and the data structure it extended further than I thought it would and that was one thing that surprised me is that I constantly found myself making more expanding changes in the classes to attach them to the database. Getting the Bcrypt to function was kind of hard and I had to learn the syntax as I made it, but it was a simple implementation, and it works as well as I hoped. One big lesson is that scalability and complexity of the base concepts like the database are very much entangled and keeping your database scalable starts with how you design it and what the data structure it has. I originally made it while just making tables for each function I needed but this is not scalable as for the upgrade to the app for this update, I needed the double map inner and outer to search through accounts then search through dates to set up the daily log. The app is now in a place where it can be scaled up without ripping up the entire app as the database and data structure are more purpose built to be organized while assisting functionality.
<br> 
<br>
Overall, this was a great refresher on the basics of design and syntax of coding. It gave me a good experience with working with essentially another person’s code because of how long ago I made this app and how little I remember of why I made decisions. 
<br>
<br>
<br>
<br>
Some of the code functionality can be scene in these videos and images of the app running in the IDE and on an actual phone: 
<br>
<br>
[Phone Test](https://youtu.be/blztU_cKNjY)
<br> 
<br>
[Functionality and Encryption Test](https://youtu.be/blztU_cKNjY)



