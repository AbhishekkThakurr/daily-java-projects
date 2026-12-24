import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Day 42 - In-Memory Pub/Sub Message Broker
 *
 * Publishers send messages to a named topic without knowing who is
 * listening. Subscribers register interest in a topic and the broker
 * delivers every new message on that topic to all of them. This is the
 * same publish/subscribe idea behind Kafka topics, Redis Pub/Sub and
 * event systems in larger applications - kept small and in memory here.
 */
public class PubSubBroker {

    /** One published message. A record keeps it immutable and simple. */
    record Message(String topic, String payload, long sequence) {
    }

    /** Anything that wants to receive messages implements this. */
    @FunctionalInterface
    interface Subscriber {
        void onMessage(Message message);
    }

    /** A named subscriber, so it can also be removed later. */
    static final class NamedSubscriber {
        final String name;
        final Subscriber handler;
        int received = 0;

        NamedSubscriber(String name, Subscriber handler) {
            this.name = name;
            this.handler = handler;
        }
    }

    static final class Broker {
        private final Map<String, List<NamedSubscriber>> topics = new HashMap<>();
        private final Map<String, List<Message>> history = new HashMap<>();
        private long nextSequence = 1;

        void subscribe(String topic, NamedSubscriber subscriber) {
            topics.computeIfAbsent(topic, t -> new ArrayList<>()).add(subscriber);
            history.putIfAbsent(topic, new ArrayList<>());
            System.out.println(subscriber.name + " subscribed to '" + topic + "'.");
        }

        boolean unsubscribe(String topic, String name) {
            List<NamedSubscriber> subscribers = topics.get(topic);
            if (subscribers == null) {
                return false;
            }
            return subscribers.removeIf(s -> s.name.equals(name));
        }

        /** Publishes to a topic and returns how many subscribers got it. */
        int publish(String topic, String payload) {
            Message message = new Message(topic, payload, nextSequence++);
            history.computeIfAbsent(topic, t -> new ArrayList<>()).add(message);

            List<NamedSubscriber> subscribers = topics.getOrDefault(topic, List.of());
            // Copy first: a handler is allowed to unsubscribe itself.
            for (NamedSubscriber subscriber : new ArrayList<>(subscribers)) {
                subscriber.received++;
                subscriber.handler.onMessage(message);
            }
            return subscribers.size();
        }

        /** Replays every past message of a topic to one late subscriber. */
        int replay(String topic, NamedSubscriber subscriber) {
            List<Message> past = history.getOrDefault(topic, List.of());
            for (Message message : past) {
                subscriber.received++;
                subscriber.handler.onMessage(message);
            }
            return past.size();
        }

        void printTopics() {
            if (topics.isEmpty()) {
                System.out.println("No topics yet.");
                return;
            }
            for (Map.Entry<String, List<NamedSubscriber>> entry : topics.entrySet()) {
                System.out.println("Topic '" + entry.getKey() + "': "
                        + entry.getValue().size() + " subscriber(s), "
                        + history.getOrDefault(entry.getKey(), List.of()).size()
                        + " message(s) published");
                for (NamedSubscriber s : entry.getValue()) {
                    System.out.println("  - " + s.name + " (received " + s.received + ")");
                }
            }
        }
    }

    private static NamedSubscriber consoleSubscriber(String name) {
        return new NamedSubscriber(name, message ->
                System.out.println("  [" + name + "] #" + message.sequence()
                        + " " + message.topic() + ": " + message.payload()));
    }

    public static void main(String[] args) {
        Broker broker = new Broker();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== In-Memory Pub/Sub Message Broker ===");
        System.out.println("Publishers send to a topic; every subscriber of that topic gets it.");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Subscribe a listener to a topic");
            System.out.println("2. Publish a message to a topic");
            System.out.println("3. Unsubscribe a listener");
            System.out.println("4. Replay a topic's history to a new listener");
            System.out.println("5. Show topics and subscribers");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.print("Topic: ");
                    String topic = scanner.nextLine().trim();
                    System.out.print("Subscriber name: ");
                    String name = scanner.nextLine().trim();
                    if (topic.isEmpty() || name.isEmpty()) {
                        System.out.println("Topic and name cannot be empty.");
                    } else {
                        broker.subscribe(topic, consoleSubscriber(name));
                    }
                }
                case "2" -> {
                    System.out.print("Topic: ");
                    String topic = scanner.nextLine().trim();
                    System.out.print("Message: ");
                    String payload = scanner.nextLine().trim();
                    if (topic.isEmpty() || payload.isEmpty()) {
                        System.out.println("Topic and message cannot be empty.");
                    } else {
                        int delivered = broker.publish(topic, payload);
                        System.out.println("Delivered to " + delivered + " subscriber(s).");
                    }
                }
                case "3" -> {
                    System.out.print("Topic: ");
                    String topic = scanner.nextLine().trim();
                    System.out.print("Subscriber name: ");
                    String name = scanner.nextLine().trim();
                    System.out.println(broker.unsubscribe(topic, name)
                            ? name + " unsubscribed from '" + topic + "'."
                            : "No subscriber named " + name + " on '" + topic + "'.");
                }
                case "4" -> {
                    System.out.print("Topic: ");
                    String topic = scanner.nextLine().trim();
                    System.out.print("New subscriber name: ");
                    String name = scanner.nextLine().trim();
                    if (topic.isEmpty() || name.isEmpty()) {
                        System.out.println("Topic and name cannot be empty.");
                    } else {
                        NamedSubscriber late = consoleSubscriber(name);
                        broker.subscribe(topic, late);
                        int replayed = broker.replay(topic, late);
                        System.out.println("Replayed " + replayed + " past message(s) to " + name + ".");
                    }
                }
                case "5" -> broker.printTopics();
                case "6" -> running = false;
                default -> System.out.println("Please enter a number from 1 to 6.");
            }
        }
        System.out.println("Broker stopped. Bye!");
        scanner.close();
    }
}
