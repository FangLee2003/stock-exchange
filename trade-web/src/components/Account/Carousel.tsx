import React, {useMemo} from 'react';
import 'react-horizontal-scrolling-menu/dist/styles.css';
import {ScrollMenu, VisibilityContext} from "react-horizontal-scrolling-menu";
import useScreen from "@/hooks/useScreen";
import get from "lodash.get";
import useService from "@/hooks/useService";

function LeftArrow() {
    const {scrollPrev} =
        React.useContext(VisibilityContext);

    return (
        <div className={"arrow"} onClick={() => scrollPrev()}>
            <i className="bi bi-arrow-left"></i>
        </div>
    );
}

function RightArrow() {
    const {scrollNext} = React.useContext(VisibilityContext);

    return (
        <div className={"arrow"} onClick={() => scrollNext()}>
            <i className="bi bi-arrow-right"></i>
        </div>
    );
}

function AccountCarousel({children,length=0}: { children: React.ReactNode[] ,length?:number}) {
    const {isTable} = useScreen();
    return (
        <React.Fragment>
            {!isTable &&
                <ScrollMenu options={{
                    ratio: 0.9,
                    rootMargin: "5px",
                    threshold: [0.01, 0.05, 0.5, 0.75, 0.95, 1]
                }} LeftArrow={LeftArrow} RightArrow={RightArrow} noPolyfill={true} scrollContainerClassName={`${length<3  ?"justify-center":""} items-center`}>
                    {/*// @ts-ignore*/}
                    {children}
                </ScrollMenu>
            }
            {isTable && <div className={"sm:grid grid-cols-2 gap-4 justify-items-center"}>
                {children}
            </div>}
        </React.Fragment>
    )
}

// export default dynamic(() => Promise.resolve(AccountCarousel), {
//     ssr: false
// })

export default AccountCarousel;