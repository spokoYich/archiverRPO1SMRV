#include <iostream>
#include <fstream>
#include <string>
#include <filesystem>

namespace fs = std::filesystem;

void compress(const std::string& inputPath, const std::string& outputPath) {
    std::ifstream in(fs::u8path(inputPath), std::ios::binary);
    std::ofstream out(fs::u8path(outputPath), std::ios::binary);

    if (!in || !out) {
        std::cerr << "Ошибка открытия файлов!" << std::endl;
        exit(1);
    }

    char current, next;
    if (!in.get(current)) {
        std::cout << "Файл пуст, сжатие завершено." << std::endl;
        return;
    }

    unsigned char count = 1;
    while (in.get(next)) {
        if (next == current && count < 255) {
            count++;
        }
        else {
            out.put(static_cast<char>(count));
            out.put(current);
            current = next;
            count = 1;
        }
    }
    out.put(static_cast<char>(count));
    out.put(current);
    std::cout << "Сжатие успешно завершено!" << std::endl;
}

void decompress(const std::string& inputPath, const std::string& outputPath) {
    std::ifstream in(fs::u8path(inputPath), std::ios::binary);
    std::ofstream out(fs::u8path(outputPath), std::ios::binary);

    if (!in || !out) {
        std::cerr << "Ошибка открытия файлов!" << std::endl;
        exit(1);
    }

    char countChar, symbol;
    while (in.get(countChar) && in.get(symbol)) {
        unsigned char count = static_cast<unsigned char>(countChar);
        for (int i = 0; i < count; ++i) {
            out.put(symbol);
        }
    }
    std::cout << "Распаковка успешно завершена!" << std::endl;
}

int main(int argc, char* argv[]) {
    system("chcp 1251");
    if (argc != 4) {
        std::cerr << "Использование: engine.exe <-c|-d> <входной_файл> <выходной_файл>" << std::endl;
        return 1;
    }

    std::string mode = argv[1];
    std::string input = argv[2];
    std::string output = argv[3];

    if (mode == "-c") {
        compress(input, output);
    }
    else if (mode == "-d") {
        decompress(input, output);
    }
    else {
        std::cerr << "Неизвестный режим: " << mode << std::endl;
        return 1;
    }

    return 0;
}
