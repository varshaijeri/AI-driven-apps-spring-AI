package com.varsha.demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/advisor")
public class TechAdvisorController {
    private  final ChatClient chatClient;
    private final ChatClient chatClientwithDefaultPersona;

    @Value("classpath:/prompts/tourist-prompt.st")
    private Resource touristPrompt;

    public TechAdvisorController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
        this.chatClientwithDefaultPersona = builder.clone()
                .defaultSystem("You are support chat bot helping with user issues on their devices")
                .build();
    }

    @GetMapping
    public String advise() {
        return chatClient.prompt()
                .user("where is Bijapur in few sentence")
                .call()
                .content();
    }

    @GetMapping("/system-prompt")
    public String systemPrompt(@RequestParam String role, @RequestParam String question) {
        return chatClient.prompt()
                .system("You are a"+ role +"Tutor")
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/default-system-prompt")
    public String defaultSystemPrompt(@RequestParam String question) {
        return chatClientwithDefaultPersona.prompt()
                .user(question)
                .call()
                .content();
    }

    @GetMapping("prompt-variable")
    public String promptVariable(@RequestParam String language, @RequestParam String task){
        PromptTemplate promptTemplate = new PromptTemplate("""
                Give me a short code snippet of {language} 
                which does this task - {task}""");
        Prompt prompt = promptTemplate.create(Map.of(
                "language", language,
                "task", task
        ));

        return "<pre>"+chatClient.prompt(prompt)
                .call()
                .content()+"</pre>";
    }

    @GetMapping("/external-prompt-file")
    public String externalPromptFile(@RequestParam String days,@RequestParam String destination,@RequestParam String preferences){
        PromptTemplate promptTemplate = new PromptTemplate(touristPrompt);
        Prompt prompt = promptTemplate.create(Map.of("days", days,
                "destination",destination,
                "preferences",preferences
                ));

        return "<pre>"+chatClient.prompt(prompt)
                .call()
                .content()+"</pre>";
    }

    @GetMapping("/conversation-history")
    public String conversationHistory(@RequestParam String followUpQuestion) {
        Message systemMessage = new SystemMessage("You are a professional tutor");
        Message userMessage = new UserMessage("Van you help me learn python in a very brief way");
        Message priorReply = new AssistantMessage("### Python in a nutshell (≈ 5 minutes read) | Concept | What it looks like | Quick tip | |---------|-------------------|----------| | **Hello, World!** | `print(\"Hello, world!\")` | `print` writes to the console. | | **Variables & Types** | `age = 27`\n" +
                "`name = \"Ada\"`\n" +
                "`price = 3.99`\n" +
                "`is_ready = True` | No need to declare a type – Python infers it. | | **Basic data structures** | **List**: `nums = [1, 2, 3]`\n" +
                "**Tuple**: `coords = (0, 5)`\n" +
                "**Dict**: `person = {\"name\": \"Bob\", \"age\": 30}`\n" +
                "**Set**: `unique = {1, 2, 2, 3}` | Use `[]` for mutable sequences, `()` for fixed‑size, `{}` for mappings or unique collections. | | **Operators** | Arithmetic: `+ - * / // % **`\n" +
                "Comparison: `== != < > <= >=`\n" +
                "Logical: `and or not` | `//` is floor division, `**` is exponentiation. | | **Control flow** | ```python\\nif score >= 90:\\n grade = 'A'\\nelif score >= 80:\\n grade = 'B'\\nelse:\\n grade = 'C'\\n``` | Indentation **is** the block delimiter – never use tabs mixed with spaces. | | **Loops** | ```python\\n# for‑each over an iterable\\nfor item in my_list:\\n print(item)\\n\\n# while loop\\nwhile n > 0:\\n n -= 1\\n``` | `break` exits, `continue` skips to next iteration, `else` runs after the loop finishes *without* a `break`. | | **Functions** | ```python\\ndef greet(name: str = \\\"world\\\") -> str:\\n return f\\\"Hello, {name}!\\\"\\n\\nmsg = greet(\\\"Alice\\\")\\n``` | • Parameters can have defaults.\n" +
                "• Type hints (`name: str`) are optional, but help tools.\n" +
                "• `return` ends the function; omit it → `None`. | | **Importing libraries** | ```python\\nimport math # whole module\\nfrom random import randint # specific name\\n``` | The standard library (e.g., `json`, `datetime`, `collections`) covers many everyday tasks. | | **List comprehensions** | `squares = [x*x for x in range(10) if x%2==0]` | Concise way to build lists; equivalent to a `for` + `if` block. | | **File I/O** | ```python\\nwith open('data.txt', 'r') as f:\\n text = f.read()\\n``` | `with` guarantees the file is closed. | | **Error handling** | ```python\\ntry:\\n result = 10 / x\\nexcept ZeroDivisionError as e:\\n print('cannot divide by zero')\\nfinally:\\n print('cleanup')\\n``` | `except` catches, `finally` always runs. | | **Classes (OOP basics)** | ```python\\nclass Dog:\\n def __init__(self, name):\\n self.name = name\\n def bark(self):\\n return f\\\"{self.name} says woof!\\\"\\n\\nspot = Dog('Spot')\\nprint(spot.bark())\\n``` | `self` is the instance itself. Use inheritance (`class Poodle(Dog): …`) when needed. | | **Virtual environments** | ```bash\\npython -m venv env # create\\nsource env/bin/activate # Unix/macOS\\nenv\\\\Scripts\\\\activate.bat # Windows\\npip install requests # install packages locally\\n``` | Keeps project dependencies isolated. | | **Running code** | • Interactive REPL: `python` (or `python -i script.py`)\n" +
                "• Script: `python myscript.py`\n" +
                "• Jupyter notebook: `pip install notebook && jupyter notebook` | REPL is great for quick experiments; notebooks are handy for data‑science work. | --- ## 3‑minute “Hello‑World” Project ```python # file: hello.py import random def greet(name: str) -> str: \"\"\"Return a friendly greeting.\"\"\" adjectives = [\"awesome\", \"brilliant\", \"fantastic\", \"splendid\"] return f\"Hello, {name}! You are {random.choice(adjectives)} today.\" if __name__ == \"__main__\": user = input(\"What is your name? \") print(greet(user)) ``` Run it: ```bash python hello.py ``` You just used: * **Modules** (`import random`) * **Function definition** (`def greet…`) * **Docstring** (`\"\"\"…\"\"\"`) * **`if __name__ == \"__main__\"`** guard (makes the file usable as a script *or* as an importable module) * **`input`/`print`** I/O --- ## Where to go next (in ~30 min chunks) | Time | Topic | Quick resource | |------|-------|----------------| | 0‑30 min | Lists, dicts, loops, comprehensions | | | 30‑60 min | Functions, default arguments, `*args`/`**kwargs` | | | 60‑90 min | File handling + `json` module | | | 90‑120 min | Simple class & inheritance | | | 120‑150 min | Virtual env + installing a 3rd‑party lib (e.g., `requests`) | | | 150‑180 min | One‑liner data‑science starter: `pandas` + `matplotlib` | | --- ## Quick cheat‑sheet (copy‑paste) ```python # ---------- basics ---------- x = 5 # int y = 2.5 # float s = \"hi\" # str b = True # bool # ---------- collections ---------- lst = [1, 2, 3] # mutable list tup = (1, 2, 3) # immutable tuple dct = {\"a\": 1, \"b\": 2} # dict st = {1, 2, 3} # set (unique) # ---------- loops ---------- for i in range(5): # 0..4 print(i) while x > 0: x -= 1 # ---------- list comprehension ---------- evens = [n for n in range(10) if n % 2 == 0] # ---------- functions ---------- def add(a, b=0): return a + b # ---------- file I/O ---------- with open(\"out.txt\", \"w\") as f: f.write(\"hello\\n\") # ---------- error handling ---------- try: 1/0 except ZeroDivisionError: print(\"oops\") finally: print(\"always runs\") # ---------- class ---------- class Counter: def __init__(self): self.n = 0 def inc(self): self.n += 1 c = Counter() c.inc() print(c.n) # 1 ``` --- ### How to keep the momentum 1. **Write a tiny script every day** – even a 5‑line file counts. 2. **Read other people’s code** (GitHub, `pip` packages). Spot patterns you don’t yet know. 3. **Play with the REPL**: type `help(str)` or `dir(list)` to explore. 4. **Ask questions** – if you hit a roadblock, just paste the error and the snippet here and we’ll debug together. Feel free to tell me which of the topics above you’d like to dive deeper into, or share a small project idea you have in mind!");
        Message newUserMessage = new UserMessage(followUpQuestion);
        Prompt prompt = new Prompt(List.of(systemMessage,userMessage,priorReply,newUserMessage));
        return chatClient.prompt(prompt)
                .call()
                .content();
    }

}
