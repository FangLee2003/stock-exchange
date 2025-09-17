import useService from "@/hooks/useService";
import validate from "@/config/validate";

const UseValidate = () => {
    const {translate} = useService();
    return validate(translate);
};

export default UseValidate;
