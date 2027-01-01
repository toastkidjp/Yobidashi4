package jp.toastkid.yobidashi4.presentation.chat

import jp.toastkid.yobidashi4.domain.model.chat.GenerativeAiModel
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull

class ChatModelIconMapperTest {

    private lateinit var subject: ChatModelIconMapper

    @BeforeEach
    fun setUp() {
        subject = ChatModelIconMapper()
    }

    @Test
    fun invoke() {
        assertNotNull(
            subject.invoke(GenerativeAiModel.default())
        )
    }

}