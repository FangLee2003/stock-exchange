import {useMediaQuery} from "react-responsive";

const useScreen = () => {
    const isMobile = useMediaQuery({maxWidth: 425});
    const isTable = useMediaQuery({
        maxWidth: 768
    })
    const isLaptop = useMediaQuery({
        minWidth: 768,
    })
    return {
        isMobile,
        isTable,
        isLaptop
    }
};

export default useScreen;
