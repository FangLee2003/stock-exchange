import useService from "@/hooks/useService";
import AboutForm from "./AboutForm";
import * as yup from "yup";
import useFormService from "@/hooks/useFormService";
import useAboutApi from "@/hooks/useAboutApi";
import styles from "./About.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import React from "react";

function ContactUs() {
    const {callApi, router, translate} = useService();
    const {handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    const {contactUs} = useAboutApi();
    // Events
    const handleContactUsSubmit = async (payload: any) => {
        let {status, notify} = await callApi(() => {
            return contactUs.initiate(payload);
        });
        notify();
    };
    return (
        <div className={styles["contact-us"]}>
            <div className="w-full flex flex-col gap-4 p-2">
                <p className="text-3xl font-semibold">
                    Let&#39;s <span className="text-primary"> Get in Touch</span>
                    <br/>
                    With Us
                </p>
                <div className="my-6 flex justify-start">
                    <a href="#!" className="mr-3 text-primary">
                        <svg
                            xmlns="http://www.w3.org/2000/svg"
                            className="h-4 w-4"
                            fill="currentColor"
                            viewBox="0 0 24 24"
                        >
                            <path
                                d="M9 8h-3v4h3v12h5v-12h3.642l.358-4h-4v-1.667c0-.955.192-1.333 1.115-1.333h2.885v-5h-3.808c-3.596 0-5.192 1.583-5.192 4.615v3.385z"/>
                        </svg>
                    </a>
                    <a href="#!" className="mx-3 text-dark">
                        <svg
                            xmlns="http://www.w3.org/2000/svg"
                            className="h-4 w-4"
                            fill="currentColor"
                            viewBox="0 0 24 24"
                        >
                            <path
                                d="M24 4.557c-.883.392-1.832.656-2.828.775 1.017-.609 1.798-1.574 2.165-2.724-.951.564-2.005.974-3.127 1.195-.897-.957-2.178-1.555-3.594-1.555-3.179 0-5.515 2.966-4.797 6.045-4.091-.205-7.719-2.165-10.148-5.144-1.29 2.213-.669 5.108 1.523 6.574-.806-.026-1.566-.247-2.229-.616-.054 2.281 1.581 4.415 3.949 4.89-.693.188-1.452.232-2.224.084.626 1.956 2.444 3.379 4.6 3.419-2.07 1.623-4.678 2.348-7.29 2.04 2.179 1.397 4.768 2.212 7.548 2.212 9.142 0 14.307-7.721 13.995-14.646.962-.695 1.797-1.562 2.457-2.549z"/>
                        </svg>
                    </a>
                    <a href="#!" className="mx-3 text-dark">
                        <svg
                            xmlns="http://www.w3.org/2000/svg"
                            className="h-4 w-4"
                            fill="currentColor"
                            viewBox="0 0 24 24"
                        >
                            <path
                                d="M12 2.163c3.204 0 3.584.012 4.85.07 3.252.148 4.771 1.691 4.919 4.919.058 1.265.069 1.645.069 4.849 0 3.205-.012 3.584-.069 4.849-.149 3.225-1.664 4.771-4.919 4.919-1.266.058-1.644.07-4.85.07-3.204 0-3.584-.012-4.849-.07-3.26-.149-4.771-1.699-4.919-4.92-.058-1.265-.07-1.644-.07-4.849 0-3.204.013-3.583.07-4.849.149-3.227 1.664-4.771 4.919-4.919 1.266-.057 1.645-.069 4.849-.069zm0-2.163c-3.259 0-3.667.014-4.947.072-4.358.2-6.78 2.618-6.98 6.98-.059 1.281-.073 1.689-.073 4.948 0 3.259.014 3.668.072 4.948.2 4.358 2.618 6.78 6.98 6.98 1.281.058 1.689.072 4.948.072 3.259 0 3.668-.014 4.948-.072 4.354-.2 6.782-2.618 6.979-6.98.059-1.28.073-1.689.073-4.948 0-3.259-.014-3.667-.072-4.947-.196-4.354-2.617-6.78-6.979-6.98-1.281-.059-1.69-.073-4.949-.073zm0 5.838c-3.403 0-6.162 2.759-6.162 6.162s2.759 6.163 6.162 6.163 6.162-2.759 6.162-6.163c0-3.403-2.759-6.162-6.162-6.162zm0 10.162c-2.209 0-4-1.79-4-4 0-2.209 1.791-4 4-4s4 1.791 4 4c0 2.21-1.791 4-4 4zm6.406-11.845c-.796 0-1.441.645-1.441 1.44s.645 1.44 1.441 1.44c.795 0 1.439-.645 1.439-1.44s-.644-1.44-1.439-1.44z"/>
                        </svg>
                    </a>
                </div>
                <p className="mb-4 flex items-center justify-start">
                    <svg
                        xmlns="http://www.w3.org/2000/svg"
                        viewBox="0 0 24 24"
                        fill="currentColor"
                        className="mr-3 p-2 h-10 w-10 bg-neutral-200 text-primary rounded-full"
                    >
                        <path
                            d="M1.5 8.67v8.58a3 3 0 003 3h15a3 3 0 003-3V8.67l-8.928 5.493a3 3 0 01-3.144 0L1.5 8.67z"/>
                        <path
                            d="M22.5 6.908V6.75a3 3 0 00-3-3h-15a3 3 0 00-3 3v.158l9.714 5.978a1.5 1.5 0 001.572 0L22.5 6.908z"/>
                    </svg>
                    info@example.com
                </p>
                <p className="mb-4 flex items-center justify-start">
                    <img className="mr-3 p-2 h-10 w-10 bg-neutral-200 text-primary rounded-full"
                         src="https://img.icons8.com/material-rounded/96/1D96F9/phone--v1.png"
                         alt="phone--v1"/>
                    0123456789
                </p>
                <p className="mb-4 flex items-center justify-start">
                    <img className="mr-3 p-2 h-10 w-10 bg-neutral-200 text-primary rounded-full"
                         src="https://img.icons8.com/material-rounded/96/1D96F9/marker.png"
                         alt="marker"/>
                    1 Hai Ba Trung, Ha Noi
                </p>
            </div>
            <form className="" onSubmit={handleSubmit(handleContactUsSubmit)}>
                <label className="">
                    {translate.form("name")}
                </label>
                <InputField
                    name="name"
                    type="name"
                    placeholder={translate.form("name")}
                />
                <label className="">
                    {translate.form("email")}
                </label>
                <InputField
                    name="email"
                    type="email"
                    placeholder={`${translate.form("email")}`}
                />
                <label className="">
                    {translate.form("message")}
                </label>
                <InputField name="message" placeholder={translate.form("message")}/>
                <Button isLoading={isSubmitting} type="submit">
                    {translate.about("contact_us_now")}
                </Button>
            </form>
        </div>
    );
}

const AuthFormWithContactUs = () => {
    const {translate} = useService();
    const schema = yup.object().shape({
        name: yup
            .string()
            .required(translate.validate("required")),
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
        message: yup
            .string()
            .required(translate.validate("required")),
    });
    return (
        <AboutForm schema={schema}>
            <ContactUs/>
        </AboutForm>
    )
}

export default AuthFormWithContactUs;
