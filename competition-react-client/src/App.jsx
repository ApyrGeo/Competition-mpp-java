import {useEffect, useRef, useState} from "react";
import './App.css'
import AddChallengeComponent from "./components/AddChallengeComponent.jsx";
import {AddChallenge, EditChallenge, GetAll, RemoveChallenge} from "./services/ChallengesService.js";
import ChallengeComponent from "./components/ChallengeComponent.jsx";
import Alert from '@mui/material/Alert';
import {WEBSOCKET_URL} from "./services/constants.js";

function App() {
    const [challenges, setChallenges] = useState([])
    const [alertMessage, setAlertMessage] = useState("");
    const connection = useRef(null);

    useEffect(() => {
        const fetchChallenges = async () => {
            try {
                const response = await GetAll();
                setChallenges(response);
            } catch (error) {
                console.error("Failed to fetch challenges:", error);
                setChallenges([]);
            }
        };

        fetchChallenges();


        const socket = new WebSocket(WEBSOCKET_URL);
        socket.addEventListener('open', () => {
            socket.send("Connected to WebSocket for challenges updates");
        })
        socket.addEventListener('message', (event) => {
            const data = JSON.parse(event.data);
            const challenge = data.challenge;
            const type = data.type;
            console.log("Received WebSocket message:", data);

            console.log(typeof(type))
            setChallenges(prev => {
                if (type === "ADD") return [...prev, challenge];
                if (type === "DELETE") return prev.filter(ch => ch.id !== challenge.id);
                if (type === "UPDATE") return prev.map(ch => ch.id === challenge.id ? { ...ch, ...challenge } : ch);
                return prev;
            });

            setAlertMessage(`${type} challenge with ID ${challenge.id}`);
            setTimeout(() => setAlertMessage(""), 1000);
        });

        connection.current = socket;
    }, []);

    const HandleAddChallenge = (challenge) => {

        AddChallenge(challenge)
            .then(() => {
                setAlertMessage("Challenge added successfully");
                setTimeout(() => {
                    setAlertMessage("")
                },1000)
            })
            .catch(err => console.log(err));
    }

    const HandleRemoveChallenge = (id) => {
        RemoveChallenge(id)
            .then(() => {
                setAlertMessage("Challenge deleted successfully");
                setTimeout(() => {
                    setAlertMessage("")
                },1000)
            })
            .catch(err => console.log(err));
    }

    const HandleEditChallenge = (id, ageGroup, challengeLength) => {
        EditChallenge(id, {ageGroup, challengeLength})
            .then(() => {
                setAlertMessage("Challenge modified successfully");
                setTimeout(() => {
                    setAlertMessage("")
                },1000)
            })
            .catch(err => alert(err));
    }

    return(
        <div className="App">
            <h1>Competition Challenges</h1>
            {alertMessage !== "" &&  <Alert severity='success'>{alertMessage}</Alert>}
            <AddChallengeComponent HandleAddChallenge={HandleAddChallenge} />
            <br/>
            <br/>
            <div className="components">
                {challenges && challenges.map(challenge => (
                    <ChallengeComponent  key={challenge.id} challenge={challenge} HandleRemoveChallenge={HandleRemoveChallenge} HandleEditChallenge={HandleEditChallenge}/>
                ))}
            </div>
        </div>
    )
}

export default App
