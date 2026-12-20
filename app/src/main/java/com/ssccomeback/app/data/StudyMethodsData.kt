package com.ssccomeback.app.data

import com.ssccomeback.app.model.StudyMethod

object StudyMethodsData {
    val methods: List<StudyMethod> = listOf(
        StudyMethod(
            id = "blurting",
            name = "Blurting Method (ব্লাটিং)",
            origin = "Global",
            tagline = "বই বন্ধ করে যা মনে আছে খাতায় না দেখে লেখা",
            bestFor = "ক, খ, অনুধাবন ও creative points মনে রাখতে",
            animKey = "blurting",
            durationHint = "15-20 min",
            steps = listOf(
                "একটি chapter-এর ছোট অংশ (2-3 page) মনোযোগ দিয়ে পড়ো।",
                "বই বন্ধ করে সাদা খাতায় যা মনে আছে সব না দেখে লিখে ফেলো।",
                "এবার বই খুলে আলাদা রঙের কলমে বাদ পড়া বা ভুল point যোগ করো।",
                "খাতার ছবি তুলে app-এ save করো এবং 15 min পর quick revise দাও।"
            ),
            sscTip = "Creative (গ, ঘ) এর মূল তথ্য ও উদাহরণ এইভাবে লিখলে পরীক্ষার হলে ভুল হয় না।"
        ),
        StudyMethod(
            id = "spaced_rep",
            name = "Adaptive Spaced Repetition (1-3-7-14-30)",
            origin = "Global",
            tagline = "ভুলে যাওয়ার ঠিক আগমুহূর্তে revision দেওয়া",
            bestFor = "দীর্ঘমেয়াদে পড়া মাথায় গেঁথে রাখতে",
            animKey = "spaced_rep",
            durationHint = "5-10 min",
            steps = listOf(
                "Note বা খাতার ছবি save করলে app নিজেই revision schedule বানাবে।",
                "প্রথমবার 15 min পর (নতুন অংশে এগোনোর সময়) আগের নোটটি দেখো।",
                "এরপর 1, 3, 7, 14 ও 30 দিন পর active recall করে Forgot/Hard/Good/Easy রেট দাও।",
                "কোনো অংশ ভুলে গেলে +15m snooze দিয়ে আবার revise করো।"
            ),
            sscTip = "BGS-এর সাল, Physics-এর সূত্র আর Chemistry-র বিক্রিয়া কখনোই ভুলবে না।"
        ),
        StudyMethod(
            id = "kaizen",
            name = "Kaizen (কাইজেন - +1% Daily)",
            origin = "Japanese",
            tagline = "প্রতিদিন ছোট ছোট 1% উন্নতির শক্তি",
            bestFor = "আলসেমি দূর করা ও পড়াশোনার flow আনতে",
            animKey = "kaizen",
            durationHint = "5 min start",
            steps = listOf(
                "বড় syllabus দেখে ভয় পেও না — শুরু করো মাত্র 1টি সূত্র বা short Q দিয়ে।",
                "প্রতিদিন আগের দিনের চেয়ে মাত্র 1টি বেশি math বা 5 min বেশি পড়ো।",
                "Daily streak ও dot countdown ধরে রাখো।"
            ),
            sscTip = "90 দিনে প্রতিদিন 1% উন্নতি করলে পরীক্ষার আগে অসাধারণ confidence চলে আসবে।"
        ),
        StudyMethod(
            id = "pomodoro",
            name = "Pomodoro Focus (25/5)",
            origin = "Japanese",
            tagline = "25 min গভীর পড়া + 5 min রিসেট বিরতি",
            bestFor = "ফোন ছাড়া একটানা focus ধরে রাখতে",
            animKey = "pomodoro",
            durationHint = "25 / 5 min",
            steps = listOf(
                "পড়ার টেবিলে একটি নির্দিষ্ট chapter/topic বেছে নাও।",
                "উপরের Pomodoro timer চালু করে টানা 25 min deep focus করো।",
                "Timer শেষ হলে 5 min উঠে হাঁটো, পানি খাও বা চোখ বিশ্রাম দাও।",
                "4টি session শেষে 15-20 min লম্বা break নাও।"
            ),
            sscTip = "Math ও Physics-এর কঠিন creative solve করার সময় দারুণ কাজ করে।"
        ),
        StudyMethod(
            id = "feynman",
            name = "Feynman Technique (ফেইনম্যান)",
            origin = "Chinese",
            tagline = "নিজে বুঝে সহজ ভাষায় অন্যকে শেখানোর অভিনয়",
            bestFor = "অনুধাবন (খ) ও জটিল science concept",
            animKey = "feynman",
            durationHint = "10 min",
            steps = listOf(
                "Topic পড়ে খাতার উপরে তার নাম লেখো।",
                "মনে করো একজন ছোট শিক্ষার্থী সামনে বসে আছে — তাকে সহজ ভাষায় বোঝাও।",
                "যে জায়গায় আটকে যাবে, বুঝবে সেখানে gap আছে।",
                "বই দেখে ওই অংশটুকু আবার সহজ করে নিজের ভাষায় লেখো।"
            ),
            sscTip = "Biology-র রক্ত সঞ্চালন বা Ohm's law এভাবে শিখলে আর মুখস্থ লাগে না।"
        ),
        StudyMethod(
            id = "three_pass",
            name = "3-Pass Reading (SQ3R)",
            origin = "Chinese",
            tagline = "একই chapter 3 বার আলাদা লক্ষ্যে পড়া",
            bestFor = "নতুন অধ্যায় দ্রুত আয়ত্ত করতে",
            animKey = "three_pass",
            durationHint = "30-45 min",
            steps = listOf(
                "Pass 1 (Scan): শিরোনাম, চিত্র ও অনুশীলনীর প্রশ্ন 5 min-এ চোখ বুলাও।",
                "Pass 2 (Deep): প্রতিটি paragraph পড়ে নিজেকে প্রশ্ন করো 'কী বলল?'",
                "Pass 3 (Exam): ক, খ, গ, ঘ-তে কী আসতে পারে তা দাগিয়ে short note বানাও।"
            ),
            sscTip = "Bangla, BGS ও Biology-র বড় chapter দ্রুত শেষ করার সেরা পদ্ধতি।"
        ),
        StudyMethod(
            id = "active_recall",
            name = "Active Recall (অ্যাক্টিভ রিকল)",
            origin = "Chinese",
            tagline = "বারবার reading নয় — মাথা থেকে টেনে বের করা",
            bestFor = "MCQ এবং ক ও খ প্রশ্নে 100% accuracy পেতে",
            animKey = "active_recall",
            durationHint = "10-15 min",
            steps = listOf(
                "Highlight করা লাইন আবার না পড়ে প্রশ্ন দেখে না দেখে উত্তর বলো।",
                "আটকে গেলেও অন্তত 30 sec মাথা খাটাও — memory connection শক্ত হয়।",
                "উত্তর মিলিয়ে ভুলগুলো আলাদা list-এ রাখো।"
            ),
            sscTip = "1 বার পড়ে 5 বার test দেওয়া, 5 বার reading পড়ার চেয়ে বেশি কার্যকর।"
        ),
        StudyMethod(
            id = "ikigai",
            name = "Ikigai (ইকিগাই লক্ষ্য)",
            origin = "Japanese",
            tagline = "কেন SSC-তে comeback করবে তার স্পষ্ট কারণ",
            bestFor = "হতাশা কমানো ও দীর্ঘমেয়াদি motivation",
            animKey = "ikigai",
            durationHint = "5 min weekly",
            steps = listOf(
                "খাতায় লেখো: তুমি কেন এই SSC Comeback চাও?",
                "কোন subject-এ strong আর কোনটিতে weak তা স্পষ্ট করো।",
                "মন ভেঙে গেলে এই লক্ষ্যটি একবার দেখে নাও।"
            ),
            sscTip = "Clear 'Why' থাকলে 90 দিনের প্রস্তুতি অনেক সহজ হয়।"
        ),
        StudyMethod(
            id = "shokunin",
            name = "Shokunin Deep Focus",
            origin = "Japanese",
            tagline = "একটি কাজকে নিখুঁত শিল্পের মতো করা",
            bestFor = "হাতের লেখা, diagram ও creative উপস্থাপনা",
            animKey = "shokunin",
            durationHint = "20 min",
            steps = listOf(
                "একসময়ে কেবল 1টি subject ও 1টি প্রশ্ন — multitasking বন্ধ।",
                "খাতায় point, underline, unit ও diagram পরিষ্কারভাবে সাজাও।",
                "শেষে নিজেই teacher-এর মতো নম্বর দাও।"
            ),
            sscTip = "Board exam-এ neat presentation অতিরিক্ত 1-2 নম্বর এনে দেয়।"
        ),
        StudyMethod(
            id = "leitner",
            name = "Leitner Flashcard Box",
            origin = "Global",
            tagline = "কঠিন প্রশ্ন বেশি আর সহজ প্রশ্ন কম revise",
            bestFor = "সূত্র, English vocab ও সংকেত",
            animKey = "leitner",
            durationHint = "10 min daily",
            steps = listOf(
                "ছোট card-এ একপাশে প্রশ্ন, অন্যপাশে উত্তর লেখো।",
                "3টি box: Box-1 (Daily), Box-2 (3 days), Box-3 (7 days)।",
                "সঠিক পারলে পরের box-এ নাও; ভুল হলে Box-1 এ ফিরিয়ে আনো।"
            ),
            sscTip = "ঘুমানোর আগে 5 min Box-1 দেখলে দ্রুত মুখস্থ হয়।"
        ),
        StudyMethod(
            id = "cornell",
            name = "Cornell Note System",
            origin = "Global",
            tagline = "খাতাকে 3 ভাগে ভাগ করে smart note তৈরি",
            bestFor = "পরীক্ষার আগের রাতের super-fast revision",
            animKey = "cornell",
            durationHint = "During study",
            steps = listOf(
                "বামের সরু কলামে keyword বা short question লেখো।",
                "ডানের বড় অংশে মূল ব্যাখ্যা, সূত্র বা চিত্র লেখো।",
                "নিচে 3 লাইনে পুরো page-এর summary নিজের ভাষায় লেখো।"
            ),
            sscTip = "Exam night-এ শুধু summary দেখলেই পুরো chapter recall হবে।"
        ),
        StudyMethod(
            id = "interleaving",
            name = "Interleaving Practice",
            origin = "Global",
            tagline = "একই অঙ্ক টানা না করে মিশিয়ে solve করা",
            bestFor = "General Math, H.Math ও Physics",
            animKey = "interleaving",
            durationHint = "40 min",
            steps = listOf(
                "এক chapter-এর 10টি একই math না করে 2-3 chapter মিশিয়ে solve করো।",
                "এতে brain শিখবে পরীক্ষার হলে কোন প্রশ্নে কোন সূত্র বসাতে হবে।",
                "ভুল হওয়া সূত্রগুলো red pen দিয়ে mark করো।"
            ),
            sscTip = "Exam hall-এ নতুন creative দেখে ঘাবড়ে যাওয়া কমায়।"
        )
    )
}
