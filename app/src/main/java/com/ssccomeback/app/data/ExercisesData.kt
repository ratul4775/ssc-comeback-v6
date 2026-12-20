package com.ssccomeback.app.data

import com.ssccomeback.app.model.ExerciseItem

object ExercisesData {
    val exercises: List<ExerciseItem> = listOf(
        ExerciseItem("pushup", "Push-ups (পুশ-আপ)", "Workout", "pushup", 45, "3 sets x 10-15 reps", "বুক, কাঁধ, হাতের শক্তি ও confidence বাড়ায়", listOf("হাত কাঁধের চেয়ে সামান্য চওড়া রাখো।", "মাথা থেকে পা একদম সোজা রাখো।", "শ্বাস নিয়ে নিচে নামো, শ্বাস ছেড়ে উপরে ওঠো।"), "No equipment needed."),
        ExerciseItem("squat", "Bodyweight Squats (স্কোয়াট)", "Workout", "squat", 50, "3 sets x 15-20 reps", "পায়ের শক্তি ও মস্তিষ্কে blood flow বাড়ায়", listOf("পা কাঁধের সমান ফাঁকা রেখে বুক উঁচু করো।", "চেয়ারে বসার মতো নিতম্ব পেছনে নামাও।", "গোড়ালিতে ভর দিয়ে ধীরে ওঠো।"), "Study break-এ করলে ঘুম দূর হয়।"),
        ExerciseItem("plank", "Plank Hold (প্ল্যাঙ্ক)", "Workout", "plank", 40, "3 sets x 30-45 sec", "Core শক্ত করে ও posture সোজা রাখে", listOf("কনুই ও পায়ের আঙুলে ভর দিয়ে শরীর তোলো।", "পেট ও কোমর এক সরলরেখায় রাখো।", "স্বাভাবিকভাবে শ্বাস নাও।"), "Desk-এ বসে পড়ার ব্যথা কমায়।"),
        ExerciseItem("jumping_jack", "Jumping Jacks (জাম্পিং জ্যাক)", "Workout", "jumping_jack", 45, "3 sets x 30-40 sec", "অলসতা ও stress তাৎক্ষণিক দূর করে", listOf("সোজা দাঁড়িয়ে হাত পাশে রাখো।", "লাফিয়ে পা ছড়িয়ে হাত মাথার উপরে তোলো।", "ছন্দ ধরে শুরুর অবস্থানে ফিরো।"), "সকালে পড়ার আগে 2 min করো।"),

        ExerciseItem("pranayama", "Box Breathing / প্রাণায়াম", "Yoga", "pranayama", 60, "5 min (4-4-4-4 cycle)", "Exam anxiety কমায় ও focus তীক্ষ্ণ করে", listOf("মেরুদণ্ড সোজা করে চোখ বন্ধ করে বসো।", "4 sec নাক দিয়ে শ্বাস নাও, 4 sec ধরে রাখো।", "4 sec ধীরে ছাড়ো এবং 4 sec থামো।"), "পরীক্ষার হলে ঢোকার আগে সেরা।"),
        ExerciseItem("cobra_stretch", "Cobra Stretch (ভুজঙ্গাসন)", "Yoga", "cobra_stretch", 40, "3 reps x 15-20 sec", "কুঁজো হয়ে পড়ার ঘাড় ও পিঠের ব্যথা কমায়", listOf("উপুড় হয়ে শুয়ে হাত কাঁধের নিচে রাখো।", "শ্বাস নিয়ে মাথা ও বুক ধীরে তোলো।", "15-20 sec hold করে ধীরে নামো।"), "চাদর বা yoga mat-এ করো।"),
        ExerciseItem("tree_pose", "Tree Pose (বৃক্ষাসন)", "Yoga", "tree_pose", 45, "20-30 sec each leg", "মনোযোগ (Focus) ও balance অসাধারণ বাড়ায়", listOf("সোজা দাঁড়িয়ে স্থির বিন্দুতে তাকাও।", "এক পা ভাঁজ করে অন্য ঊরুর ভেতরে রাখো।", "দুই হাত জোড় করে balance ধরে রাখো।"), "মন বিক্ষিপ্ত হলে 1 min করো।"),
        ExerciseItem("child_pose", "Child’s Pose (বালাসন)", "Yoga", "child_pose", 50, "1-2 min relax", "মস্তিষ্কের ক্লান্তি ও headache কমায়", listOf("হাঁটু গেড়ে গোড়ালির ওপর বসো।", "সামনে ঝুঁকে কপাল মেঝেতে রাখো।", "হাত সামনে লম্বা করে শান্ত শ্বাস নাও।"), "ঘুমানোর আগে সেরা।"),

        ExerciseItem("mewing", "Mewing Posture (মিউইং)", "Jawline", "mewing", 60, "Daily posture habit", "চোয়াল (Jawline) ও মুখের গড়ন তীক্ষ্ণ করে", listOf("ঠোঁট হালকা বন্ধ রাখো, দাঁত কাছাকাছি রাখো।", "পুরো জিহ্বা মুখের উপরের তালুতে লাগিয়ে রাখো।", "সবসময় নাক দিয়ে শ্বাস নাও।"), "পড়ার সময় সচেতনভাবে করো।"),
        ExerciseItem("chin_tuck", "Chin Tucks (চিন টাক)", "Jawline", "chin_tuck", 45, "3 sets x 12 reps", "Double chin কমায় ও jawline sharp করে", listOf("সোজা বসে সামনে তাকাও।", "থুতনি পেছনের দিকে ঠেলে দাও।", "3-4 sec hold করে ছেড়ে দাও।"), "Forward head posture ঠিক করে।"),
        ExerciseItem("jaw_clench", "Jawline Lift & Neck Ext.", "Jawline", "jaw_clench", 45, "2 sets x 10 reps (5 sec)", "চোয়াল ও গলার নিচের পেশি টানটান করে", listOf("মাথা হালকা পেছনে তুলে উপরে তাকাও।", "নিচের ঠোঁট উপরের ঠোঁটের ওপর তোলো।", "5 sec hold করে সোজা করো।"), "দাঁতে জোর করে clench করবে না।"),
        ExerciseItem("cheek_lift", "Cheekbone Lift (চিকবোন)", "Jawline", "cheek_lift", 40, "2 sets x 12 reps", "মুখের ফোলাভাব কমায় ও গালের shape সুন্দর করে", listOf("ঠোঁট দিয়ে 'O' shape করে হালকা হাসো।", "গালের পেশি উপরে উঠছে অনুভব করো।", "5 sec hold করে relax করো।"), "সকালে মুখ ধোয়ার পর করো।"),
        ExerciseItem("neck_stretch", "Side Neck Jawline Stretch", "Jawline", "neck_stretch", 45, "2 x 15 sec each side", "ঘাড় ও চোয়ালের পাশের টান কমিয়ে symmetry রাখে", listOf("সোজা বসে মাথা ধীরে ডান কাঁধে কাত করো।", "চোয়াল হালকা তুলে stretch অনুভব করো।", "15 sec পর বাম পাশে করো।"), "কোনো ঝাঁকুনি ছাড়া ধীরে করো।")
    )
}
