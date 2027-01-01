public class Essai {

    static class Animal {
        String cri() {
            return "...";
        }

        String parler() {
            return "Je dis " + cri();
        }
    }

    static class Chat extends Animal {
        @Override
        String cri() {
            return "miaou";
        }
    }

    public static void main(String[] args) {
        Animal animal = new Chat();
        System.out.println(animal.parler());
    }
}
