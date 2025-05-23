import {useEffect, useState} from "react";
import './App.css'
import AddChallengeComponent from "./components/AddChallengeComponent.jsx";
import {AddChallenge, EditChallenge, GetAll, RemoevChallenge} from "./services/ChallengesService.js";
import ChallengeComponent from "./components/ChallengeComponent.jsx";

function App() {
    const [challenges, setChallenges] = useState([])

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
    }, []);

    const HandleAddChallenge = (challenge) => {

        AddChallenge(challenge)
            .then(new_challenge => {
                setChallenges(prevChallenges => [...prevChallenges, new_challenge])
                alert("Challenge added successfully");
            })
            .catch(err => console.log(err));
    }

    const HandleRemoveChallenge = (id) => {
        RemoevChallenge(id)
            .then(() => {
                setChallenges(prevChallenges => prevChallenges.filter(challenge => challenge.id !== id))
                alert("Challenge removed successfully");
            })
            .catch(err => console.log(err));
    }

    const HandleEditChallenge = (id, ageGroup, challengeLength) => {
        EditChallenge(id, {ageGroup, challengeLength})
            .then(updatedChallenge => {
                setChallenges(prevChallenges => prevChallenges.map(challenge => {
                    if (challenge.id === id) {
                        return {...challenge, ageGroup: updatedChallenge.ageGroup, challengeLength: updatedChallenge.challengeLength}
                    }
                    return challenge;
                }));
                alert("Challenge updated successfully");
            })
            .catch(err => alert(err));
    }

    return(
        <div className="App">
            <h1>Competition Challenges</h1>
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
