package com.example.kidroots.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kidroots.data.ChildRepository
import com.example.kidroots.domain.Quiz
import com.example.kidroots.domain.Story
import com.example.kidroots.domain.StoryPage
import com.example.kidroots.domain.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChildViewModel : ViewModel() {
    private val repository = ChildRepository()

    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val _xp = MutableStateFlow(0)
    val xp: StateFlow<Int> = _xp.asStateFlow()

    val level: Int get() = (_xp.value / 100) + 1
    val progress: Int get() = _xp.value % 100
    val streak: Int = 3 // Static for now

    val quizzes = listOf(
        Quiz("What color do you get when you mix red and blue?", listOf("Green", "Purple", "Orange", "Pink"), 1, 20),
        Quiz("How many legs does a spider have?", listOf("4", "6", "8", "10"), 2, 20),
        Quiz("Which planet is closest to the Sun?", listOf("Earth", "Venus", "Mercury", "Mars"), 2, 20),
        Quiz("If your friend is sad, what is the kindest thing to do?", listOf("Ignore them", "Make fun of them", "Ask if they are okay", "Walk away"), 2, 30),
        Quiz("You found a wallet on the ground. What should you do?", listOf("Keep the money", "Leave it there", "Return it to the owner", "Give it to a stranger"), 2, 30),
        Quiz("A classmate is being left out at lunch. What do you do?", listOf("Join in leaving them out", "Invite them to sit with you", "Laugh at them", "Ignore it"), 1, 30),
        Quiz("What is honesty?", listOf("Saying what people want to hear", "Always telling the truth", "Keeping secrets", "Being very quiet"), 1, 20),
        Quiz("If you accidentally break something, what should you do?", listOf("Hide it", "Blame someone else", "Tell the truth and apologize", "Run away"), 2, 30),
        Quiz("Which of these is a safe thing to do online?", listOf("Share your home address", "Talk to strangers", "Tell a trusted adult if something feels wrong", "Click every link"), 2, 25),
        Quiz("How many planets are in our Solar System?", listOf("7", "8", "9", "10"), 1, 20)
    )

    val stories = listOf(
        Story(
            title = "The Kind Boy and the Butterfly",
            emoji = "🦋",
            colorStart = 0xFFA8EDEA,
            colorEnd = 0xFFFED6E3,
            textColor = 0xFF1A1A2E,
            value = "Kindness",
            pages = listOf(
                StoryPage("Arjun was walking to school one morning when he saw a butterfly with a broken wing lying on the path.", "🦋"),
                StoryPage("Other children walked past quickly. But Arjun stopped, picked up the butterfly gently, and placed it safely on a flower.", "🌸"),
                StoryPage("A week later, Arjun was sad because he had lost his favourite pen. His friend Meera found it and returned it.", "🖊️"),
                StoryPage("Meera said, 'I remembered how kind you were to that butterfly. Kindness always comes back.'", "💖"),
                StoryPage("Arjun smiled and remembered — every act of kindness, big or small, makes the world a better place.", "🌍")
            ),
            lesson = "Small acts of kindness have a big impact on the world around you."
        ),
        Story(
            title = "Riya Tells the Truth",
            emoji = "✨",
            colorStart = 0xFFFFECD2,
            colorEnd = 0xFFFCB69F,
            textColor = 0xFF1A1A2E,
            value = "Honesty",
            pages = listOf(
                StoryPage("Riya accidentally knocked over her mother's favourite vase while playing indoors.", "🏺"),
                StoryPage("She panicked. She thought about hiding the pieces or blaming the cat.", "😰"),
                StoryPage("But Riya remembered what her teacher said: 'Honesty takes courage, but it builds trust.'", "🏫"),
                StoryPage("Riya went to her mother and said, 'Maa, I broke the vase by accident. I'm really sorry.'", "🙏"),
                StoryPage("Her mother hugged her and said, 'I'm proud of you for telling the truth. That means more to me than any vase.'", "🤗")
            ),
            lesson = "Being honest, even when it's hard, builds trust and makes you stronger."
        ),
        Story(
            title = "The Sharing Tree",
            emoji = "🌳",
            colorStart = 0xFFD4FC79,
            colorEnd = 0xFF96E6A1,
            textColor = 0xFF1A1A2E,
            value = "Respect",
            pages = listOf(
                StoryPage("In a village there was a big mango tree that belonged to everyone. Children played under it every day.", "🌳"),
                StoryPage("One day, a new boy named Karan moved to the village. The other children wouldn't let him play near the tree.", "\uD83D\uDE14"),
                StoryPage("Priya noticed and said, 'This tree belongs to everyone. Karan should be welcome here too.'", "🤝"),
                StoryPage("The children realised they were being unfair. They apologised to Karan and invited him to play.", "😊"),
                StoryPage("From that day on, the tree was truly a sharing tree — a place where everyone was respected and included.", "🌈")
            ),
            lesson = "Respecting others means treating everyone fairly and making everyone feel welcome."
        ),
        Story(
            title = "Safe on the Internet",
            emoji = "🛡️",
            colorStart = 0xFFA1C4FD,
            colorEnd = 0xFFC2E9FB,
            textColor = 0xFF1A1A2E,
            value = "Safety",
            pages = listOf(
                StoryPage("Anika loved playing games online. One day, a stranger sent her a message asking for her home address.", "💬"),
                StoryPage("Anika felt uncomfortable. Something didn't feel right.", "😟"),
                StoryPage("She remembered what her parents taught her: 'Never share personal information with strangers online.'", "🔒"),
                StoryPage("Anika didn't reply. Instead, she went straight to her father and showed him the message.", "👨‍👧"),
                StoryPage("Her father was proud of her. 'You did exactly the right thing, Anika. Always tell a trusted adult.'", "⭐")
            ),
            lesson = "Never share personal information online. Always tell a trusted adult if something feels wrong."
        )
    )

    init {
        fetchProfile()
    }

    fun fetchProfile() {
        viewModelScope.launch {
            val user = repository.getCurrentUserProfile()
            _userProfile.value = user
            _xp.value = user?.xp ?: 0
        }
    }

    fun updateProfile(displayName: String, ageGroup: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateProfile(displayName, ageGroup)
            fetchProfile()
            onDone()
        }
    }

    fun submitAnswer(quizIdx: Int, selectedIdx: Int) {
        val quiz = quizzes[quizIdx]
        val isCorrect = selectedIdx == quiz.ans
        val earned = if (isCorrect) quiz.xp else 0
        val name = _userProfile.value?.displayName ?: "Explorer"

        viewModelScope.launch {
            if (earned > 0) {
                _xp.value = repository.addXp(earned)
            }
            repository.saveAssessment(name, quiz.q, isCorrect, earned)
        }
    }

    fun logout() {
        repository.logout()
    }
}
