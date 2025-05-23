import {useState} from "react";
import './AddChallengeComponent.css';

function AddChallengeComponent ({HandleAddChallenge}) {

    const [challengeLength, setChallengeLength] = useState("Length50");
    const [ageGroup, setAgeGroup] = useState("Group_6_8");

    const HandleButtonClick = (event) => {
        let challenge = {
            ageGroup: ageGroup,
            challengeLength: challengeLength
        }
        HandleAddChallenge(challenge);
        console.log("challenge added")
        event.preventDefault();
    }

    return (
        <form id="exampleForm">
            <label htmlFor="group">Grupa de varsta: </label>
            <select
                value={ageGroup}
                onChange={e => setAgeGroup(e.target.value)}
                id="group"
                name="group"
                className="form-select"
            >
                <option value="Group_6_8">6-8 ani</option>
                <option value="Group_9_11">9-11 ani</option>
                <option value="Group_12_15">12-15 ani</option>
            </select>

            <br /><br />

            <label htmlFor="length">Lungimea: </label>
            <select
                value={challengeLength}
                onChange={e => setChallengeLength(e.target.value)}
                id="length"
                name="length"
                className="form-select"
            >
                <option value="Length50">50 metri</option>
                <option value="Length100">100 metri</option>
                <option value="Length1000">1000 metri</option>
                <option value="Length1500">1500 metri</option>
            </select>

            <br /><br />

            <button type="submit" onClick={HandleButtonClick} className="form-button">
                Submit
            </button>
        </form>
    )
}

export default AddChallengeComponent