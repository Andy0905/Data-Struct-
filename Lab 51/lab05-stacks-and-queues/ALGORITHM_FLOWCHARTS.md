# Algorithm Flowcharts - Lab 5

Each operation is drawn as a flowchart (text version that prints anywhere, plus a
Mermaid version if the file is viewed on GitHub or in VS Code with a Mermaid
preview). The logic matches `src/ArrayStack.java` and `src/ArrayQueue.java` line
for line.

---

## 1. `push(x)` - ArrayStack

```
        start push(x)
              |
              v
     +-------------------+
     |  top == cap - 1 ? |
     +-------------------+
        yes |     | no
            v     v
   throw overflow  top = top + 1
                   data[top] = x
                        |
                        v
                      return
```

```mermaid
flowchart TD
    A([push x]) --> B{isFull?}
    B -- yes --> C[/throw IllegalStateException: overflow/]
    B -- no --> D[top = top + 1]
    D --> E[data top = x]
    E --> F([return])
```

## 2. `pop()` - ArrayStack

```
        start pop()
              |
              v
     +---------------+
     |   top == -1 ? |
     +---------------+
        yes |     | no
            v     v
  throw underflow  value = data[top]
                   data[top] = 0
                   top = top - 1
                        |
                        v
                   return value
```

```mermaid
flowchart TD
    A([pop]) --> B{isEmpty?}
    B -- yes --> C[/throw IllegalStateException: underflow/]
    B -- no --> D[value = data top]
    D --> E[clear data top]
    E --> F[top = top - 1]
    F --> G([return value])
```

`peek()` is the same flow without the two mutation steps: check empty, then return
`data[top]`.

## 3. `enqueue(x)` - ArrayQueue (circular)

```
        start enqueue(x)
               |
               v
        +--------------+
        | size == cap ?|
        +--------------+
          yes |     | no
              v     v
     throw overflow   rear = (rear + 1) % cap
                      data[rear] = x
                      size = size + 1
                             |
                             v
                           return
```

```mermaid
flowchart TD
    A([enqueue x]) --> B{isFull?}
    B -- yes --> C[/throw IllegalStateException: overflow/]
    B -- no --> D[rear = (rear + 1) mod capacity]
    D --> E[data rear = x]
    E --> F[size = size + 1]
    F --> G([return])
```

## 4. `dequeue()` - ArrayQueue (circular)

```
        start dequeue()
               |
               v
         +-------------+
         |  size == 0 ?|
         +-------------+
           yes |     | no
               v     v
     throw underflow   value = data[front]
                       data[front] = 0
                       front = (front + 1) % cap
                       size = size - 1
                              |
                              v
                     +----------------+
                     | size == 0 ?    |
                     +----------------+
                       yes |    | no
                           v    v
                front = 0, rear = -1   (nothing)
                           |    |
                           +----+
                              |
                              v
                        return value
```

```mermaid
flowchart TD
    A([dequeue]) --> B{isEmpty?}
    B -- yes --> C[/throw IllegalStateException: underflow/]
    B -- no --> D[value = data front]
    D --> E[clear data front]
    E --> F[front = (front + 1) mod capacity]
    F --> G[size = size - 1]
    G --> H{size == 0?}
    H -- yes --> I[front = 0, rear = -1]
    H -- no --> J([return value])
    I --> J
```

## 5. Undo simulation (`NoteUndoDemo.type` / `undo`)

```
 type(word):                          undo():
   history.isFull ?                     history.isEmpty ?
     yes -> refuse edit                   yes -> "nothing to undo", return false
     no  -> history.push(len(note))       no  -> len = history.pop()
            note += " " + word                   note.setLength(len)
            return true                          return true
```

```mermaid
flowchart LR
    subgraph type
        T1([type word]) --> T2{history full?}
        T2 -- yes --> T3[/print refused/]
        T2 -- no --> T4[history.push len note]
        T4 --> T5[append word to note]
    end
    subgraph undo
        U1([undo]) --> U2{history empty?}
        U2 -- yes --> U3[/return false/]
        U2 -- no --> U4[len = history.pop]
        U4 --> U5[note.setLength len]
        U5 --> U6([return true])
    end
```

## 6. Help-desk simulation (`HelpDeskSimulation`)

```
 arrive(name):                        serve():
   waiting.isFull ?                     waiting.isEmpty ?
     yes -> print "refused"               yes -> print "nobody waiting"
     no  -> ticket = nextTicket++         no  -> ticket = waiting.dequeue()
            names[ticket] = name                print "served" + names[ticket]
            waiting.enqueue(ticket)
```

The queue inside the help desk is the same circular `ArrayQueue`, so the
wrap-around behaviour in section 4 applies directly to the customer line.
