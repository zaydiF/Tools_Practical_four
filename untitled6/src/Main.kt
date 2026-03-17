import java.io.File

// Исключения
class InvalidInputDataException(message: String) : Exception(message)
class FileSizeOutOfRangeException(message: String) : Exception(message)

// Отладочный класс
data class DebugLogger(private val isDebug: Boolean = false) {
    fun log(message: String) {
        if (isDebug) println("[DEBUG] $message")
    }

    fun logArrayInfo(arr: List<Int>, message: String) {
        if (isDebug) {
            println("[DEBUG] $message")
            println("[DEBUG] Размер: ${arr.size}, мин: ${arr.minOrNull()}, макс: ${arr.maxOrNull()}, сумма: ${arr.sum()}")
        }
    }
}

class ArchiveManager(private val debugLogger: DebugLogger = DebugLogger(false)) {
    fun findOptimalArchive(s: Int, fileSizes: List<Int>): Pair<Int, Int> {
        validateInput(s, fileSizes)
        val sorted = fileSizes.sorted()
        debugLogger.logArrayInfo(sorted, "Отсортированные размеры файлов")

        val maxUsers = findMaxUsers(s, sorted)
        debugLogger.log("Максимальное число пользователей: $maxUsers")

        val maxFile = findMaxFileSizeForMaxUsers(s, sorted, maxUsers)
        debugLogger.log("Максимальный размер файла: $maxFile")

        return Pair(maxUsers, maxFile)
    }

    private fun validateInput(s: Int, fileSizes: List<Int>) {
        if (s <= 0 || s > 10000) {
            throw InvalidInputDataException("Размер свободного места должен быть 1..10000, получено $s")
        }
        if (fileSizes.isEmpty()) {
            throw InvalidInputDataException("Список файлов пуст")
        }
        fileSizes.forEach { size ->
            if (size <= 0 || size > 100) {
                throw FileSizeOutOfRangeException("Размер файла $size вне допустимого диапазона (1..100)")
            }
        }
    }

    private fun findMaxUsers(s: Int, sorted: List<Int>): Int {
        var space = s
        var count = 0
        for (size in sorted) {
            if (space >= size) {
                space -= size
                count++
            } else break
        }
        return count
    }

    private fun findMaxFileSizeForMaxUsers(s: Int, sorted: List<Int>, maxUsers: Int): Int {
        if (maxUsers == 0) return 0
        val sumMin = sorted.take(maxUsers - 1).sum()
        val remaining = s - sumMin
        debugLogger.log("Сумма первых ${maxUsers - 1} файлов: $sumMin, остаток: $remaining")

        val lastMin = if (maxUsers > 1) sorted[maxUsers - 1] else 0
        var maxFile = 0
        for (size in sorted) {
            if (size <= remaining && size >= lastMin) {
                maxFile = size
            }
            if (size > remaining) break
        }
        return maxFile
    }
}

// Класс для чтения данных из файла
class FileReader {
    fun readInputFile(filename: String): Pair<Int, List<Int>> {
        val lines = File(filename).readLines()
        if (lines.isEmpty()) throw InvalidInputDataException("Файл пуст")

        val firstLineParts = lines[0].split(" ").map { it.toIntOrNull() }
        if (firstLineParts.size != 2 || firstLineParts.any { it == null }) {
            throw InvalidInputDataException("Первая строка должна содержать два числа: S и N")
        }
        val s = firstLineParts[0]!!
        val n = firstLineParts[1]!!

        val fileSizes = lines.drop(1).take(n).map { line ->
            line.toIntOrNull() ?: throw InvalidInputDataException("Некорректное число в строке: $line")
        }

        if (fileSizes.size != n) {
            throw InvalidInputDataException("Ожидалось $n файлов, получено ${fileSizes.size}")
        }

        return Pair(s, fileSizes)
    }
}

// Встроенные простые тесты (без использования внешних библиотек)
fun runTests() {
    println("=== ЗАПУСК ТЕСТОВ ===")
    val manager = ArchiveManager()

    // Вспомогательные функции для тестирования
    fun assertEquals(expected: Any, actual: Any, message: String) {
        if (expected != actual) {
            throw AssertionError("❌ $message: ожидалось $expected, получено $actual")
        } else {
            println("  ✅ $message")
        }
    }

    fun assertThrows(block: () -> Unit): Boolean {
        return try {
            block()
            false
        } catch (e: Exception) {
            true
        }
    }

    // Тест 1: пример из условия
    run {
        val (users, file) = manager.findOptimalArchive(100, listOf(80, 30, 50, 40))
        assertEquals(2, users, "Пример: число пользователей")
        assertEquals(50, file, "Пример: максимальный файл")
    }

    // Тест 2: простой случай (ИСПРАВЛЕНО)
    run {
        val (users, file) = manager.findOptimalArchive(50, listOf(20, 30, 40, 10))
        assertEquals(2, users, "Простой случай: число пользователей")
        assertEquals(40, file, "Простой случай: максимальный файл")
    }

    // Тест 3: все файлы помещаются
    run {
        val (users, file) = manager.findOptimalArchive(100, listOf(30, 20, 40, 10))
        assertEquals(4, users, "Все файлы: число пользователей")
        assertEquals(40, file, "Все файлы: максимальный файл")
    }

    // Тест 4: исключение при недопустимом S
    run {
        val ok = assertThrows { manager.findOptimalArchive(0, listOf(10)) }
        if (ok) println("  ✅ Недопустимый S (0) – исключение получено")
        else throw AssertionError("❌ Ожидалось исключение при S=0")
    }

    // Тест 5: исключение при недопустимом размере файла
    run {
        val ok = assertThrows { manager.findOptimalArchive(100, listOf(150)) }
        if (ok) println("  ✅ Недопустимый размер файла (150) – исключение получено")
        else throw AssertionError("❌ Ожидалось исключение при размере 150")
    }

    println("=== ВСЕ ТЕСТЫ ПРОЙДЕНЫ ===\n")
}

fun main() {
    // Запускаем встроенные тесты
    runTests()

    // Пример работы с файлом
    try {
        // Создаём временный файл с данными из условия
        val testFile = File("test_input.txt")
        testFile.writeText("100 4\n80\n30\n50\n40")

        val reader = FileReader()
        val (s, fileSizes) = reader.readInputFile("test_input.txt")
        println("Прочитаны данные из файла: S = $s, файлы = $fileSizes")

        val manager = ArchiveManager(DebugLogger(true)) // включаем отладку
        val (maxUsers, maxFile) = manager.findOptimalArchive(s, fileSizes)

        println("ИТОГОВЫЙ РЕЗУЛЬТАТ:")
        println("Максимальное число пользователей: $maxUsers")
        println("Максимальный размер файла: $maxFile")

        // Удаляем временный файл
        testFile.delete()
    } catch (e: InvalidInputDataException) {
        println("Ошибка входных данных: ${e.message}")
    } catch (e: FileSizeOutOfRangeException) {
        println("Ошибка размера файла: ${e.message}")
    } catch (e: Exception) {
        println("Непредвиденная ошибка: ${e.message}")
    }
}